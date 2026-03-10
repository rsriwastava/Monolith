package com.quantlab.core.service;

import com.quantlab.core.model.*;
import com.quantlab.core.repository.OrderRepository;
import com.quantlab.core.util.Mapper;
import com.quantlab.core.util.RedisUtils;
import com.quantlab.core.util.WebSocketConnectionManager;
import com.quantlab.core.websocket.OrderStatusFeedStreamService;
import com.market.proto.tr.OrderResponse;
import com.market.proto.tr.PlaceOrder;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import static com.quantlab.core.model.Constants.*;

@Service
public class InteractiveService {

    public static Logger logger = LoggerFactory.getLogger(InteractiveService.class);
    private OrderRepository orderRepository;
    private TrService trService;
    private OrderStatusFeedStreamService orderStatusFeedStreamService;
    public static HashMap<String, String> orderIdMap = new HashMap<String, String>();
    public static HashMap<String, LoginDetails> loginDetailsMap = new HashMap<>();
    private WebSocketConnectionManager socketHandler;
    private Mapper mapper;
    // static HashMap<String, RMSSubLimits> activeUserBalance = new HashMap<>();
    static HashMap<String, Double> usersMargin = new HashMap<>();

    private RedisUtils redisUtils;

    public InteractiveService(OrderRepository orderRepository,
            OrderStatusFeedStreamService orderStatusFeedStreamService, TrService trService,
            WebSocketConnectionManager socketHandler, Mapper mapper, RedisUtils redisUtils) {
        this.orderRepository = orderRepository;
        this.orderStatusFeedStreamService = orderStatusFeedStreamService;
        this.trService = trService;
        this.socketHandler = socketHandler;
        this.mapper = mapper;
        this.redisUtils = redisUtils;
    }

    static HashMap<String, Double> activeUserBalance = new HashMap<>();

    public void getOrderIDDetails() {
        Map<String, OrderDetails> orders = orderRepository.findKeys(OD_TR + "*");
        for (OrderDetails details : orders.values()) {
            orderIdMap.put(details.getNestOrderNumber(), details.getOrderUniqueIdentifier());
        }

        Map<String, List<OrderDetails>> groupedBySignalID = orders.values().stream()
                .filter(order -> (SIGNAL_ORDER_STATUS_PENDING.equalsIgnoreCase(order.getSignalOrderStatus())))
                .collect(Collectors.groupingBy(OrderDetails::getSignalID));

        for (Map.Entry<String, List<OrderDetails>> entry : groupedBySignalID.entrySet()) {
            String signalId = entry.getKey();
            List<OrderDetails> ordersList = entry.getValue();
            OrderDetails orderDetails = ordersList.get(0);
            LoginDetails loginDetails = new LoginDetails();
            loginDetails.setCugUser(
                    orderDetails.getCugUser().booleanValue() ? UserType.CUG.getValue() : UserType.NON_CUG.getValue());
            loginDetails.setAccountiD(orderDetails.getAccountId());
            loginDetails.setUserSeesionId(orderDetails.getUserSessionID());
            loginDetails.setJSessionId(orderDetails.getJSessionID());
            loginDetails.setUserId(orderDetails.getUserId());
            loginDetails.setTrToken(orderDetails.getTrToken());
            loginDetails.setBrokerName(orderDetails.getBrokerName());
            loginDetails.setBranchId(orderDetails.getBranchId());
            loginDetails.setProductAlias(orderDetails.getProductAlias());
            loginDetailsMap.put(orderDetails.getUserId(), loginDetails);
        }

    }

    public List<OrderResponse> processOrders(com.market.proto.tr.PlaceOrderRequest request) {

        LoginDetails loginDetails = new LoginDetails();
        loginDetails.setTrToken(request.getTrToken());
        loginDetails.setAccountiD(request.getOrders(0).getAccountId());
        loginDetails.setUserId(request.getOrders(0).getUserId());
        loginDetails.setJSessionId(request.getJSessionID());
        loginDetails.setUserSeesionId(request.getUserSessionID());
        loginDetails
                .setCugUser(request.getCugUser().getValue() ? UserType.CUG.getValue() : UserType.NON_CUG.getValue());
        loginDetails.setBrokerName(request.getBrokerName());
        loginDetails.setBranchId(request.getBranchId());
        loginDetails.setProductAlias(request.getOrders(0).getProductAlias());
        loginDetailsMap.put(request.getOrders(0).getUserId(), loginDetails);
        socketHandler.connectUser(loginDetails);
        socketHandler.waitForConnectionAck(loginDetails);

        List<PlaceOrder> buyOrders = request.getOrdersList().stream()
                .filter(order -> ORDER_TYPE_BUY.equalsIgnoreCase(order.getTransactionType())).toList();
        List<PlaceOrder> sellOrders = request.getOrdersList().stream()
                .filter(order -> ORDER_TYPE_SELL.equalsIgnoreCase(order.getTransactionType())).toList();
        List<OrderResponse> orderResponseList = new CopyOnWriteArrayList<>();

        if (!sellOrders.isEmpty() && !buyOrders.isEmpty())
            saveOrderDetailsToRedis(request, PLACE_ORDER_STATUS_PENDING, PLACE_ORDER_STATUS_PENDING);
        else if (sellOrders.isEmpty() && !buyOrders.isEmpty())
            saveOrderDetailsToRedis(request, PLACE_ORDER_STATUS_NA, PLACE_ORDER_STATUS_PENDING);
        else if (!sellOrders.isEmpty() && buyOrders.isEmpty())
            saveOrderDetailsToRedis(request, PLACE_ORDER_STATUS_PENDING, PLACE_ORDER_STATUS_NA);

        updateRedisPlaceOrderStatus(buyOrders, PLACE_ORDER_STATUS_PLACED);

        List<CompletableFuture<OrderResponse>> buyFutures = buyOrders.stream()
                .map(order -> CompletableFuture.supplyAsync(() -> placeOrder(order, loginDetails)))
                .collect(Collectors.toList());

        List<CompletableFuture<OrderResponse>> sellFutures = new ArrayList<>();

        if ((buyOrders.isEmpty() && !sellOrders.isEmpty())
                || (request.getExitFlag().getValue() && !sellOrders.isEmpty())) {
            updateRedisPlaceOrderStatus(sellOrders, PLACE_ORDER_STATUS_PLACED);
            sellFutures = sellOrders.stream()
                    .map(order -> CompletableFuture.supplyAsync(() -> placeOrder(order, loginDetails)))
                    .collect(Collectors.toList());
        }

        CompletableFuture<Void> allBuyDone = CompletableFuture.allOf(buyFutures.toArray(new CompletableFuture[0]));
        CompletableFuture<Void> allSellDone = CompletableFuture.allOf(sellFutures.toArray(new CompletableFuture[0]));

        CompletableFuture.allOf(allBuyDone, allSellDone).join();

        orderResponseList.addAll(buyFutures.stream().map(CompletableFuture::join).toList());
        orderResponseList.addAll(sellFutures.stream().map(CompletableFuture::join).toList());

        updateOrderDetailsInRedis(orderResponseList);

        request.getOrdersList().forEach(order -> {
            OrderDetails orderDetails = orderRepository
                    .getOrderDetailsFromRedis(OD_TR + order.getOrderUniqueIdentifier());
            if (orderDetails != null) {
                orderDetails.setInitialState(1);
                orderRepository.saveOrderDetailsToRedis(OD_TR + order.getOrderUniqueIdentifier(), orderDetails);
            }
        });
        return orderResponseList;

    }

    public void updateRedisPlaceOrderStatus(List<PlaceOrder> orders, String status) {
        for (PlaceOrder order : orders) {
            OrderDetails orderDetails = orderRepository
                    .getOrderDetailsFromRedis(OD_TR + order.getOrderUniqueIdentifier());
            if (orderDetails != null) {
                if (ORDER_TYPE_SELL.equalsIgnoreCase(order.getTransactionType())) {
                    orderDetails.setInitialState(1);
                    orderDetails.setSellOrdersStatus(status);
                } else if (ORDER_TYPE_BUY.equalsIgnoreCase(order.getTransactionType())) {
                    orderDetails.setInitialState(1);
                    orderDetails.setBuyOrderStatus(status);
                }
                orderRepository.saveOrderDetailsToRedis(OD_TR + order.getOrderUniqueIdentifier(), orderDetails);
            }
        }
    }

    public void updateRedisOrderDetailsPlaceOrderStatus(List<OrderDetails> orders, String status) {
        for (OrderDetails order : orders) {
            OrderDetails orderDetails = orderRepository
                    .getOrderDetailsFromRedis(OD_TR + order.getOrderUniqueIdentifier());
            if (orderDetails != null) {
                if (ORDER_TYPE_SELL.equalsIgnoreCase(order.getTransactionType())) {
                    orderDetails.setSellOrdersStatus(status);
                } else if (ORDER_TYPE_BUY.equalsIgnoreCase(order.getTransactionType())) {
                    orderDetails.setBuyOrderStatus(status);
                }
                orderRepository.saveOrderDetailsToRedis(OD_TR + order.getOrderUniqueIdentifier(), orderDetails);
            }
        }
    }

    public OrderResponse placeOrder(PlaceOrder order, LoginDetails loginDetails) {
        try {
            // MarginRequest marginRequest = createMarginRequest(order, loginDetails);
            // MarginResponse marginResponse = trService.getMarginDetails(marginRequest,
            // loginDetails);
            //// PlaceOrderRequest request3 = createPlaceOrderRequest(order);
            //// PlaceOrderResponse response3 = trService.placeOrder(request3,
            // loginDetails);
            // logger.info("Margin Response :" + marginResponse);
            // if (marginResponse != null) {
            // logger.info("MarginResponse is not null for order: {} available Cash : {} ",
            // marginResponse.getOrderMargin(), marginResponse.getAvailableCash());
            // }
            // if (marginResponse != null &&
            // STATUS_OK.equalsIgnoreCase(marginResponse.getStat())) {
            // if (Double.parseDouble(marginResponse.getOrderMargin()) <
            // Double.parseDouble(marginResponse.getAvailableCash())) {

            PlaceOrderRequest request = createPlaceOrderRequest(order);
            PlaceOrderResponse response = trService.placeOrder(request, loginDetails);
            logger.info("Place Order response :" + response);
            if (response != null && STATUS_OK.equalsIgnoreCase(response.getStat())) {
                orderIdMap.put(response.getOrderNumber(), order.getOrderUniqueIdentifier());
                return OrderResponse.newBuilder().setOrderNumber(response.getOrderNumber())
                        .setOrderUniqueIdentifier(order.getOrderUniqueIdentifier()).setStatus(response.getStat())
                        .build();
            } else {
                OrderDetails orderDetails = orderRepository.getOrderDetailsFromRedis(OD_TR + order.getUniqueKey());
                if (orderDetails == null) {
                    orderDetails = new OrderDetails();
                } else
                    redisUtils.markSignalAsCompleted(request.getUniqueKey().split("_")[4], List.of(orderDetails));

                return OrderResponse.newBuilder().setOrderUniqueIdentifier(order.getOrderUniqueIdentifier())
                        .setErrorMessage(response != null ? response.getEmsg() : "PlaceOrderResponse is null")
                        .setStatus(response != null ? response.getStat() : STATUS_NOT_OK).build();
            }

            // } else {
            // onMarginFailure(marginResponse, order.getOrderUniqueIdentifier());
            // return
            // OrderResponse.newBuilder().setOrderUniqueIdentifier(order.getOrderUniqueIdentifier()).setErrorMessage("Margin
            // Not Available").setStatus(STATUS_NOT_OK).build();
            // }
            // } else {
            // onMarginFailure(marginResponse, order.getOrderUniqueIdentifier());
            // return
            // OrderResponse.newBuilder().setOrderUniqueIdentifier(order.getOrderUniqueIdentifier()).setErrorMessage(marginResponse
            // != null ? marginResponse.getEmsg() : "MarginResponse is
            // null").setStatus(marginResponse != null ? marginResponse.getStat() :
            // STATUS_NOT_OK).build();
            // }
        } catch (Exception ex) {
            return OrderResponse.newBuilder()
                    .setOrderUniqueIdentifier(order.getOrderUniqueIdentifier())
                    .setErrorMessage("Exception: " + ex.getMessage())
                    .setStatus(STATUS_NOT_OK)
                    .build();
        }
    }

    private MarginRequest createMarginRequest(PlaceOrder order, LoginDetails loginDetails) {
        MarginRequest request = null;

        if (order != null) {

            request = MarginRequest.builder()
                    .actid(order.getAccountId())
                    .uid(order.getUserId())
                    .brokname(loginDetails.getBrokerName())
                    .exch(order.getExchange())
                    .segment(order.getSegment()) // assuming segment same as exchange segment
                    .tokenNo(order.getTokenNo())
                    .pcode(order.getProductCode())
                    .branchid(loginDetails.getBranchId())
                    .price(String.valueOf(order.getPrice() / 1000))
                    .qty(String.valueOf(order.getLotSize() * order.getNoLots() * order.getMultiply()))
                    .ttranstype(order.getTransactionType())
                    .prctyp(order.getPriceType())
                    .trigPrice(String.valueOf(order.getTriggerPrice()))
                    // .brokname("NA") // default or set if available
                    // .branchid("NA") // default or set if available
                    // .sqrOffAbsOrticks("NA") // default
                    // .sqrOffvalue(0.0) // default
                    // .slAbsOrticks("NA") // default
                    // .slvalue(0.0) // default
                    // .tSLticks(null) // default
                    // .trailingSL("NA") // default
                    .build();

        }
        return request;
    }

    private PlaceOrderRequest createPlaceOrderRequest(PlaceOrder order) {

        // double modifiedPrice =
        // ORDER_TYPE_BUY.equalsIgnoreCase(order.getTransactionType()) ?
        // ((order.getPrice()) * 1.02): ( (order.getPrice())* 0.98);
        // double price = modifiedPrice / 1000.0;
        double price = order.getPrice() / 1000.0;
        double roundedPrice = Math.round(price / 0.05) * 0.05;

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setS_prdt_ali(order.getProductAlias()); // You can update this if needed
        request.setUid(order.getUserId()); // Mapping from order object
        request.setActid(order.getAccountId()); // Example mapping
        request.setTsym(order.getTradingSymbol());
        request.setExch(order.getExchange());
        request.setTtranstype(order.getTransactionType());
        request.setRet(order.getRetention());
        request.setPrctyp(order.getPriceType());
        request.setQty(String.valueOf(order.getLotSize() * order.getNoLots() * order.getMultiply()));
        request.setDiscqty("0");
        request.setMktPro("NA");
        request.setPrice(String.format("%.2f", roundedPrice));
        request.setTrigPrice("0");
        request.setPcode(order.getProductCode());
        request.setDateDays("NA");
        request.setAMO(order.getAfterMarketOrder());
        request.setPosSquareFlg(order.getPositionSquareOffFlag());
        request.setMinQty(String.valueOf(order.getMinimumQuantity()));
        // request.setBrokerClient(String.valueOf(order.getBrokerClient()));
        // request.setNaicCode(order.getNaicCode());
        request.setOrderSource("MOB");
        // request.setUserTag(order.getUserTag());
        // request.setExch_Algo_Id(order.getExchangeAlgoId());
        // request.setExch_Algo_Category(order.getExchangeAlgoCategory());
        request.setRemarks("{\"appId\":\"IBALGO\"}");
        // request.setCriteriaAttribute("attribute1");
        request.setUniqueKey(order.getUniqueKey());
        request.setChannel("WEB");
        // request.setIpAddress(order.getIpAddress());
        // request.setUserAgent(order.getUserAgent());
        // request.setAppInstallID(order.getAppInstallId());
        // request.setAuctionNumber(order.getAuctionNumber());
        // request.setCtclId(order.getCtclId());
        return request;
    }

    public List<ModifyOrderResponse> modifyOrders(List<ModifyOrderRequest> modifyOrderRequests,
            LoginDetails loginDetails) {

        List<ModifyOrderResponse> modifyOrderResponses = new CopyOnWriteArrayList<>();
        CompletableFuture<Void> modifyOrderFuture = CompletableFuture.runAsync(() -> {
            for (ModifyOrderRequest modifyOrderRequest : modifyOrderRequests) {
                ModifyOrderResponse modifyOrderResponse = null;
                try {
                    logger.info("Triggering Modify order request : " + modifyOrderRequest);

                    String redisKey = OD_TR + orderIdMap.get(modifyOrderRequest.getNstordno());
                    if (!redisUtils.isModify(redisKey)) {
                        logger.info(
                                "Order is Not Modified since the states is changed in Redis, skipping modification for order: "
                                        + modifyOrderRequest.getNstordno());
                        continue;
                    }
                    modifyOrderResponse = trService.ModifyOrder(modifyOrderRequest, loginDetails);
                    logger.info("Triggering Modify orders response : " + modifyOrderResponse);
                    modifyOrderResponses.add(modifyOrderResponse);
                } catch (Exception e) {
                    logger.error("Error modifying order: " + e.getMessage());
                }
            }
        });
        try {
            modifyOrderFuture.get();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return modifyOrderResponses;

    }

    private void saveOrderDetailsToRedis(com.market.proto.tr.PlaceOrderRequest request, String sellOrderStatus,
            String buyOrderStatus) {
        List<PlaceOrder> orders = request.getOrdersList();
        for (PlaceOrder order : orders) {
            OrderDetails orderDetails = new OrderDetails();
            orderDetails.setOrderCount(0);
            orderDetails.setTrToken(request.getTrToken());
            orderDetails.setCugUser(request.getCugUser().getValue());
            orderDetails.setUserSessionID(request.getUserSessionID());
            orderDetails.setJSessionID(request.getJSessionID());
            orderDetails.setSignalID(request.getSignalID());
            orderDetails.setTenantID(request.getTenantID());
            orderDetails.setExitFlag(request.getExitFlag().getValue());
            orderDetails.setSellOrdersStatus(sellOrderStatus);
            orderDetails.setBuyOrderStatus(buyOrderStatus);
            orderDetails.setExchangeAlgoId(order.getExchangeAlgoId());
            orderDetails.setExchangeAlgoCategory(order.getExchangeAlgoCategory());
            orderDetails.setLotSize(order.getLotSize());
            orderDetails.setNoLots(order.getNoLots());
            orderDetails.setMultiply(order.getMultiply());
            orderDetails.setProductAlias(order.getProductAlias());
            orderDetails.setUserId(order.getUserId());
            orderDetails.setAccountId(order.getAccountId());
            orderDetails.setTradingSymbol(order.getTradingSymbol());
            orderDetails.setExchange(order.getExchange());
            orderDetails.setTransactionType(order.getTransactionType());
            orderDetails.setRetention(order.getRetention());
            orderDetails.setPriceType(order.getPriceType());
            orderDetails.setQuantity(order.getQuantity());
            orderDetails.setDisclosedQuantity(order.getDisclosedQuantity());
            orderDetails.setMarketProtection(order.getMarketProtection());
            orderDetails.setPrice(order.getPrice());
            orderDetails.setTriggerPrice(order.getPrice());
            orderDetails.setModifiedBasePrice(order.getPrice());
            orderDetails.setProductCode(order.getProductCode());
            orderDetails.setDateDays(order.getDateDays());
            orderDetails.setAfterMarketOrder(order.getAfterMarketOrder());
            orderDetails.setPositionSquareOffFlag(order.getPositionSquareOffFlag());
            orderDetails.setMinimumQuantity(order.getMinimumQuantity());
            orderDetails.setBrokerClient(order.getBrokerClient());
            orderDetails.setNaicCode(order.getNaicCode());
            orderDetails.setOrderSource(order.getOrderSource());
            orderDetails.setUserTag(order.getUserTag());
            orderDetails.setExchangeAlgoId(order.getExchangeAlgoId());
            orderDetails.setExchangeAlgoCategory(order.getExchangeAlgoCategory());
            orderDetails.setRemarks(order.getRemarks());
            orderDetails.setCriteriaAttribute(order.getCriteriaAttribute());
            orderDetails.setUniqueKey(order.getUniqueKey());
            orderDetails.setChannel(order.getChannel());
            orderDetails.setIpAddress(order.getIpAddress());
            orderDetails.setUserAgent(order.getUserAgent());
            orderDetails.setAppInstallId(order.getAppInstallId());
            orderDetails.setAuctionNumber(order.getAuctionNumber());
            orderDetails.setCtclId(order.getCtclId());
            orderDetails.setSegment(order.getSegment());
            orderDetails.setOrderUniqueIdentifier(order.getOrderUniqueIdentifier());
            orderDetails.setTokenNo(order.getTokenNo());
            orderDetails.setSignalOrderStatus(SIGNAL_ORDER_STATUS_NOT_PLACED);
            orderDetails.setSocketFlag(SOCKET_FLAG_NO);
            orderDetails.setInitialState(0);
            orderDetails.setModifyFlag(false);
            if (orderDetails.getTransactionType().equalsIgnoreCase(ORDER_TYPE_SELL)) {
                orderDetails.setSellOrdersStatus(sellOrderStatus);
                orderDetails.setBuyOrderStatus(PLACE_ORDER_STATUS_NA);
            } else {
                orderDetails.setSellOrdersStatus(PLACE_ORDER_STATUS_NA);
                orderDetails.setBuyOrderStatus(buyOrderStatus);
            }
            orderRepository.saveOrderDetailsToRedis(OD_TR + order.getOrderUniqueIdentifier(), orderDetails);
        }
    }

    public void onExecutionReport(OrderStatusFeed orderStatusFeed) {
        logger.info("orderStatusFeed :" + orderStatusFeed);
        // String redisKey = OD_TR + orderIdMap.get(orderStatusFeed.getNon());
        // logger.info("redisKey : " + redisKey);

        String redisKey = null;
        if (redisKey != null) {
            OrderDetails existingOrderDetails = orderRepository.getOrderDetailsFromRedis(redisKey);
            String orderStatus = existingOrderDetails.getOrderStatus();
            existingOrderDetails = mapper.convertToOrderDetails(existingOrderDetails, orderStatusFeed,
                    orderIdMap.get(orderStatusFeed.getNon()));
            OSFMapper osfMapper = mapper.mapFromOrderStatusFeed(orderStatusFeed,
                    orderIdMap.get(orderStatusFeed.getNon()));
            osfMapper.setOrderUniqueIdentifier(orderIdMap.get(orderStatusFeed.getNon()));
            if (orderStatusFeed.getOs().equalsIgnoreCase(STATUS_NOT_MODIFIED)
                    && orderStatus.equalsIgnoreCase(PLACE_ORDER_STATUS_COMPLETED)) {
                return;
            }
            orderStatusFeedStreamService.sendOrderBookUpdate(osfMapper);
            ;
            existingOrderDetails.setModifyFlag(true);
            // orderRepository.saveOrderDetailsToRedis(redisKey, existingOrderDetails);
        } else {
            logger.info("onExecutionReport orderStatusFeed : " + orderStatusFeed);
            // logger.info("Order Map : " + orderIdMap);
        }
    }

    public void onMarginFailure(MarginResponse marginResponse, String orderUniqueIdentifier) {

        OSFMapper osfMapper = new OSFMapper();
        osfMapper.setOrderUniqueIdentifier(orderUniqueIdentifier);
        osfMapper.setRejectedReasonMargin(MARGIN_NOT_AVAILABLE);
        osfMapper.setMessageCode(MARGIN_REJECT_CODE);
        osfMapper.setOrderStatus(ORDER_STATUS_PENDING);
        osfMapper.setAvailableCash(marginResponse.getAvailableCash());
        osfMapper.setMarginUsed(marginResponse.getMarginUsed());
        osfMapper.setOrderMargin(marginResponse.getOrderMargin());
        osfMapper.setInsufficientFund(marginResponse.getInsufficientFund());
        String redisKey = OD_TR + orderUniqueIdentifier;
        orderStatusFeedStreamService.sendOrderBookUpdate(osfMapper);
        OrderDetails existingOrderDetails = orderRepository.getOrderDetailsFromRedis(redisKey);
        existingOrderDetails.setMarginUsed(osfMapper.getMarginUsed());
        existingOrderDetails.setAvailableCash(osfMapper.getAvailableCash());
        existingOrderDetails.setOrderStatus(osfMapper.getOrderStatus());
        existingOrderDetails.setOrderMargin(osfMapper.getOrderMargin());
        existingOrderDetails.setInsufficientFund(osfMapper.getInsufficientFund());
        existingOrderDetails.setRejectedReasonMargin(osfMapper.getRejectedReasonMargin());
        existingOrderDetails.setMessageCode(osfMapper.getMessageCode());
        orderRepository.saveOrderDetailsToRedis(redisKey, existingOrderDetails);

    }

    public void updateOrderDetailsInRedis(List<OrderResponse> responses) {

        for (int i = 0; i < responses.size(); i++) {
            OrderResponse orderResponse = responses.get(i);
            if (orderResponse != null && orderResponse.getStatus().equalsIgnoreCase(STATUS_OK))
                orderIdMap.put(orderResponse.getOrderNumber(), orderResponse.getOrderUniqueIdentifier());

        }
        for (int i = 0; i < responses.size(); i++) {
            OrderResponse orderResponse = responses.get(i);
            OrderDetails orderDetails = orderRepository
                    .getOrderDetailsFromRedis(OD_TR + orderResponse.getOrderUniqueIdentifier());
            if (orderDetails != null) {
                orderDetails.setPlaceOrderResponse(orderResponse.toString());
                if (orderResponse != null && orderResponse.getStatus().equalsIgnoreCase(STATUS_OK)) {
                    orderDetails.setSignalOrderStatus(SIGNAL_ORDER_STATUS_PENDING);
                    orderDetails.setNestOrderNumber(orderResponse.getOrderNumber());
                    if (orderDetails.getTransactionType().equalsIgnoreCase(ORDER_TYPE_SELL))
                        orderDetails.setSellOrdersStatus("Placed");
                    else if (orderDetails.getTransactionType().equalsIgnoreCase(ORDER_TYPE_BUY))
                        orderDetails.setBuyOrderStatus("Placed");

                } else {
                    orderDetails.setErrorMsg(orderResponse.getErrorMessage());
                    orderDetails.setSignalOrderStatus(SIGNAL_ORDER_STATUS_COMPLETED);
                }
                logger.info("Order Details in the update Order Details  : " + orderDetails);

                orderRepository.saveOrderDetailsToRedis(OD_TR + orderDetails.getOrderUniqueIdentifier(), orderDetails);
            }

        }
    }

    public Double fetchBalance(LoginDetails userLoginDetails) throws Exception {
        if (activeUserBalance.containsKey(userLoginDetails.getUserId())) {
            Double userBalance = activeUserBalance.get(userLoginDetails.getUserId());
            if (userBalance != null) {
                if (userBalance != 0.0) {
                    return userBalance;
                } else {
                    return storeBalance(userLoginDetails);
                }
            } else {
                activeUserBalance.remove(userLoginDetails.getUserId());
                return storeBalance(userLoginDetails);
            }
        } else {
            return storeBalance(userLoginDetails);
        }
    }

    public Double storeBalance(LoginDetails userLoginDetails) throws Exception {
        UserBalanceResponse balanceResponse = trService.getUserBalance(userLoginDetails);
        if (balanceResponse == null) {
            logger.error("Balance response is null for user: {}", userLoginDetails.getUserId());
            return 0.0;
        }
        double calculatedMargin = calculateUserMargin(balanceResponse, userLoginDetails.getUserId());
        Double netCashAvailable = balanceResponse.getNetcashavailable() != null
                ? Double.parseDouble(balanceResponse.getNetcashavailable())
                : 0.0;
        logger.info("Margins user {} calculatedMargin={}, netCashAvailable={}, storingNetCashAvailable={}",
                userLoginDetails.getUserId(), calculatedMargin, netCashAvailable,
                balanceResponse.getNetcashavailable());
        if (netCashAvailable < calculatedMargin)
            netCashAvailable = calculatedMargin;

        activeUserBalance.put(userLoginDetails.getUserId(), netCashAvailable);

        return netCashAvailable;

    }

    private double calculateUserMargin(UserBalanceResponse response, String clientId) {

        try {
            double collateralMargin = Double.parseDouble(response.getDirectcollateralvalue()
                    + response.getAdhocmargin()
                    + response.getStockValuation()
                    + response.getNotionalcash());

            double totalMargin = Integer.parseInt(response.getOpeningBalance())
                    + collateralMargin
                    + Integer.parseInt(response.getPayinAmt())
                    - Math.abs(Integer.parseInt(response.getPayoutAmt()));

            double netAvailableMargin = totalMargin
                    - Math.abs(Integer.parseInt(response.getUtilizedamount()));

            return netAvailableMargin;
        } catch (Exception e) {
            logger.error("Error calculating user margin for clientId {}, response {}: {}", clientId, response,
                    e.getMessage());
            return 0.0;
        }
    }
}
