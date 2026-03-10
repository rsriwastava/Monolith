package com.quantlab.core.util;

import com.quantlab.core.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.quantlab.core.model.Constants.*;

@Component
public class Mapper {

    public Number convertStringToNumber(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0.0;
        }
    }

    public OSFMapper mapFromOrderStatusFeed(OrderStatusFeed orderStatusFeed, String orderUniqueIdentifier) {
        OSFMapper osfMapper = new OSFMapper();

        osfMapper.setName(defaultIfNull(orderStatusFeed.getName(), ""));
        osfMapper.setOrderStatus(defaultIfNull(orderStatusFeed.getOs(), ""));
        osfMapper.setNestOrderNumber(defaultIfNull(orderStatusFeed.getNon(), ""));
        osfMapper.setFilledQuantity(defaultIfNull(orderStatusFeed.getFs(), 0));
        osfMapper.setUnfilledSize(defaultIfNull(orderStatusFeed.getUf(), 0));
        osfMapper.setOrderDuration(defaultIfNull(orderStatusFeed.getOd(), ""));
        osfMapper.setReportType(defaultIfNull(orderStatusFeed.getRpt(), ""));
        osfMapper.setTokenOrSymbol(defaultIfNull(orderStatusFeed.getTk(), ""));
        osfMapper.setExchangeOrderId(defaultIfNull(orderStatusFeed.getEoi(), ""));
        osfMapper.setRequestId(defaultIfNull(orderStatusFeed.getReqid(), ""));
        osfMapper.setTradePrice(defaultIfNull(orderStatusFeed.getFillprc(), 0.0));
        osfMapper.setOrderGenerationType(defaultIfNull(orderStatusFeed.getOrdgentype(), ""));
        osfMapper.setExchangeTimestamp(defaultIfNull(orderStatusFeed.getExchtim(), ""));
        osfMapper.setSymorderId(defaultIfNull(orderStatusFeed.getSyomid(), ""));
        osfMapper.setTradeId(defaultIfNull(orderStatusFeed.getFillid(), ""));
        osfMapper.setValidDate(defaultIfNull(orderStatusFeed.getValdate(), ""));
        osfMapper.setOrderCriteria(defaultIfNull(orderStatusFeed.getOrdcrtria(), ""));
        osfMapper.setCustomText(defaultIfNull(orderStatusFeed.getCustmtxt(), ""));
        osfMapper.setOrderUserMessage(defaultIfNull(orderStatusFeed.getOumsg(), ""));
        osfMapper.setGuiOrderId(defaultIfNull(orderStatusFeed.getGuiordid(), ""));
        osfMapper.setOrderInitialStatus(defaultIfNull(orderStatusFeed.getOrdintsts(), ""));
        osfMapper.setTransactionType(defaultIfNull(orderStatusFeed.getTt(), ""));
        osfMapper.setAccountId(defaultIfNull(orderStatusFeed.getA(), ""));
        osfMapper.setUserId(defaultIfNull(orderStatusFeed.getU(), ""));
        osfMapper.setQuantity(defaultIfNull(orderStatusFeed.getQtf(), 0));
        osfMapper.setPrice(defaultIfNull(orderStatusFeed.getPtf(), 0.0));
        osfMapper.setPriceType(defaultIfNull(orderStatusFeed.getPt(), ""));
        osfMapper.setUnfilledQuantity(defaultIfNull(orderStatusFeed.getUf(), 0));
        osfMapper.setToken(defaultIfNull(orderStatusFeed.getTk(), ""));
        osfMapper.setTradingSymbol(defaultIfNull(orderStatusFeed.getTs(), ""));
        osfMapper.setDisclosedQuantity(defaultIfNull(orderStatusFeed.getDiscqty(), 0));
        osfMapper.setTriggerPrice(defaultIfNull(orderStatusFeed.getTrigprc(), 0.0));
        osfMapper.setProductCode(defaultIfNull(orderStatusFeed.getProd(), ""));
        osfMapper.setUniqueKey(defaultIfNull(orderStatusFeed.getUnqkey(), ""));
        osfMapper.setAvailableCash("");
        osfMapper.setMarginUsed("");
        osfMapper.setOrderMargin("");
        osfMapper.setInsufficientFund("");
        osfMapper.setRejectedReasonMargin("");
        osfMapper.setOrderUniqueIdentifier(orderUniqueIdentifier);
        osfMapper.setMessageCode("");
        osfMapper.setE(defaultIfNull(orderStatusFeed.getE(), ""));
        osfMapper.setTxt(defaultIfNull(orderStatusFeed.getTxt(), ""));
        osfMapper.setUsecs((Long) defaultIfNull(orderStatusFeed.getUsecs(), 0.0));
        osfMapper.setSsboe((Long) defaultIfNull(orderStatusFeed.getSsboe(), 0.0));

        return osfMapper;
    }

    private static <T> T defaultIfNull(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }

    public OrderDetails convertToOrderDetails(OrderDetails existingOrderDetails, OrderStatusFeed orderStatusFeed,
            String uniquKey) {

        OrderDetails orderDetails = null;
        if (existingOrderDetails != null)
            orderDetails = existingOrderDetails;
        else
            orderDetails = new OrderDetails();

        if (orderStatusFeed.getTt().equalsIgnoreCase(ORDER_TYPE_BUY))
            orderDetails.setBuyOrderStatus("Placed");
        else if (orderStatusFeed.getTt().equalsIgnoreCase(ORDER_TYPE_SELL))
            orderDetails.setSellOrdersStatus("Placed");
        orderDetails.setSocketFlag(SOCKET_FLAG_YES);
        orderDetails.setName(orderStatusFeed.getName());
        orderDetails.setTransactionType(orderStatusFeed.getTt());
        orderDetails.setAccountId(orderStatusFeed.getA());
        orderDetails.setUserId(orderStatusFeed.getU());
        orderDetails.setQuantity(orderStatusFeed.getQtf());
        orderDetails.setPrice(orderStatusFeed.getPtf());
        orderDetails.setOrderStatus(orderStatusFeed.getOs());
        orderDetails.setPriceType(orderStatusFeed.getPt());
        orderDetails.setNestOrderNumber(orderStatusFeed.getNon());
        orderDetails.setFilledQuantity(orderStatusFeed.getFs());
        orderDetails.setUnfilledSize(orderStatusFeed.getUf());
        orderDetails.setOrderDuration(orderStatusFeed.getOd());
        orderDetails.setReportType(orderStatusFeed.getRpt());
        orderDetails.setTokenNo(orderStatusFeed.getTk());
        orderDetails.setExchangeOrderId(orderStatusFeed.getEoi());
        orderDetails.setTradingSymbol(orderStatusFeed.getTs());
        orderDetails.setRequestId(orderStatusFeed.getReqid());
        orderDetails.setDisclosedQuantity(orderStatusFeed.getDiscqty());
        orderDetails.setTradePrice(orderStatusFeed.getFillprc());
        orderDetails.setTriggerPrice(orderStatusFeed.getTrigprc());
        orderDetails.setOrderGenerationType(orderStatusFeed.getOrdgentype());
        orderDetails.setProductCode(orderStatusFeed.getProd());
        orderDetails.setExchangeTimestamp(String.valueOf(orderStatusFeed.getExchtim()));
        orderDetails.setSymorderId(orderStatusFeed.getSyomid());
        orderDetails.setTradeId(orderStatusFeed.getFillid());
        orderDetails.setDateDays(orderStatusFeed.getValdate());
        orderDetails.setCriteriaAttribute(orderStatusFeed.getOrdcrtria());
        orderDetails.setCustomText(orderStatusFeed.getCustmtxt());
        orderDetails.setOrderUserMessage(orderStatusFeed.getOumsg());
        orderDetails.setGuiOrderId(orderStatusFeed.getGuiordid());
        orderDetails.setOrderUniqueIdentifier(existingOrderDetails.getOrderUniqueIdentifier());
        orderDetails.setOrderInitialStatus(orderStatusFeed.getOrdintsts());

        return orderDetails;
    }

    public com.market.proto.tr.OrderStatusFeed getOrderFeed(OSFMapper osfMapper) {
        if (osfMapper.getOrderStatus().equalsIgnoreCase(STATUS_NOT_MODIFIED)) {
            return null;
        }

        return com.market.proto.tr.OrderStatusFeed.newBuilder()
                .setName(osfMapper.getName() != null ? osfMapper.getName() : "")
                .setOrderStatus(osfMapper.getOrderStatus() != null ? osfMapper.getOrderStatus() : "")
                .setNestOrderNumber(osfMapper.getNestOrderNumber() != null ? osfMapper.getNestOrderNumber() : "")
                .setFilledQuantity(osfMapper.getFilledQuantity() != null ? osfMapper.getFilledQuantity().intValue() : 0)
                .setUnfilledSize(osfMapper.getUnfilledSize() != null ? osfMapper.getUnfilledSize().intValue() : 0)
                .setOrderDuration(osfMapper.getOrderDuration() != null ? osfMapper.getOrderDuration() : "")
                .setReportType(osfMapper.getReportType() != null ? osfMapper.getReportType() : "")
                .setTokenOrSymbol(osfMapper.getTokenOrSymbol() != null ? osfMapper.getTokenOrSymbol() : "")
                .setExchangeOrderId(osfMapper.getExchangeOrderId() != null ? osfMapper.getExchangeOrderId() : "")
                .setRequestId(osfMapper.getRequestId() != null ? osfMapper.getRequestId() : "")
                .setTradePrice(osfMapper.getTradePrice() != null ? osfMapper.getTradePrice() : 0.0)
                .setOrderGenerationType(
                        osfMapper.getOrderGenerationType() != null ? osfMapper.getOrderGenerationType() : "")
                .setExchangeTimestamp(osfMapper.getExchangeTimestamp() != null ? osfMapper.getExchangeTimestamp() : "")
                .setSymorderId(osfMapper.getSymorderId() != null ? osfMapper.getSymorderId() : "")
                .setTradeId(osfMapper.getTradeId() != null ? osfMapper.getTradeId() : "")
                .setValidDate(osfMapper.getValidDate() != null ? osfMapper.getValidDate() : "")
                .setOrderCriteria(osfMapper.getOrderCriteria() != null ? osfMapper.getOrderCriteria() : "")
                .setCustomText(osfMapper.getCustomText() != null ? osfMapper.getCustomText() : "")
                .setOrderUserMessage(osfMapper.getOrderUserMessage() != null ? osfMapper.getOrderUserMessage() : "")
                .setGuiOrderId(osfMapper.getGuiOrderId() != null ? osfMapper.getGuiOrderId() : "")
                .setOrderInitialStatus(
                        osfMapper.getOrderInitialStatus() != null ? osfMapper.getOrderInitialStatus() : "")
                .setTransactionType(osfMapper.getTransactionType() != null ? osfMapper.getTransactionType() : "")
                .setAccountId(osfMapper.getAccountId() != null ? osfMapper.getAccountId() : "")
                .setUserId(osfMapper.getUserId() != null ? osfMapper.getUserId() : "")
                .setQuantity(osfMapper.getQuantity() != null ? osfMapper.getQuantity().intValue() : 0)
                .setPrice(osfMapper.getPrice() != null ? osfMapper.getPrice() : 0.0)
                .setPriceType(osfMapper.getPriceType() != null ? osfMapper.getPriceType() : "")
                .setUnfilledQuantity(
                        osfMapper.getUnfilledQuantity() != null ? osfMapper.getUnfilledQuantity().intValue() : 0)
                .setToken(osfMapper.getToken() != null ? osfMapper.getToken() : "")
                .setTradingSymbol(osfMapper.getTradingSymbol() != null ? osfMapper.getTradingSymbol() : "")
                .setDisclosedQuantity(
                        osfMapper.getDisclosedQuantity() != null ? osfMapper.getDisclosedQuantity().intValue() : 0)
                .setTriggerPrice(osfMapper.getTriggerPrice() != null ? osfMapper.getTriggerPrice() : 0.0)
                .setProductCode(osfMapper.getProductCode() != null ? osfMapper.getProductCode() : "")
                .setUniqueKey(osfMapper.getOrderUniqueIdentifier() != null ? osfMapper.getOrderUniqueIdentifier() : "")
                .setAvailableCash(osfMapper.getAvailableCash() != null ? osfMapper.getAvailableCash() : "")
                .setMarginUsed(osfMapper.getMarginUsed() != null ? osfMapper.getMarginUsed() : "")
                .setOrderMargin(osfMapper.getOrderMargin() != null ? osfMapper.getOrderMargin() : "")
                .setInsufficientFund(osfMapper.getInsufficientFund() != null ? osfMapper.getInsufficientFund() : "")
                .setRejectedReasonMargin(
                        osfMapper.getRejectedReasonMargin() != null ? osfMapper.getRejectedReasonMargin() : "")
                .setOrderUniqueIdentifier(
                        osfMapper.getOrderUniqueIdentifier() != null ? osfMapper.getOrderUniqueIdentifier() : "")
                .setMessageCode(osfMapper.getMessageCode() != null ? osfMapper.getMessageCode() : "")
                .setTxt(osfMapper.getTxt() != null ? osfMapper.getTxt() : "")
                .setE(osfMapper.getE() != null ? osfMapper.getE() : "")
                .setUsecs(osfMapper.getUsecs() != null ? String.valueOf(osfMapper.getUsecs()) : "")
                .setSsboe(osfMapper.getSsboe() != null ? String.valueOf(osfMapper.getSsboe()) : "")
                .build();

    }

    public com.market.proto.tr.PositionResponse mapPositionResponseToProto(
            com.quantlab.core.model.PositionResponse model) {
        com.market.proto.tr.PositionResponse.Builder builder = com.market.proto.tr.PositionResponse.newBuilder();

        if (model.getExchange() != null)
            builder.setExchange(model.getExchange());
        if (model.getTsym() != null)
            builder.setTsym(model.getTsym());
        if (model.getNetqty() != null)
            builder.setNetqty(model.getNetqty());
        if (model.getNetamt() != null)
            builder.setNetamt(model.getNetamt());
        if (model.getPcode() != null)
            builder.setPcode(model.getPcode());
        if (model.getMtoM() != null)
            builder.setMtoM(model.getMtoM());
        if (model.getBEP() != null)
            builder.setBep(model.getBEP());
        if (model.getLTP() != null)
            builder.setLtp(model.getLTP());
        if (model.getInstname() != null)
            builder.setInstname(model.getInstname());
        if (model.getExpdate() != null)
            builder.setExpdate(model.getExpdate());
        if (model.getOpttype() != null)
            builder.setOpttype(model.getOpttype());
        if (model.getStikeprc() != null)
            builder.setStikeprc(model.getStikeprc());
        if (model.getBuyavgprc() != null)
            builder.setBuyavgprc(model.getBuyavgprc());
        if (model.getSellavgprc() != null)
            builder.setSellavgprc(model.getSellavgprc());
        if (model.getBqty() != null)
            builder.setBqty(model.getBqty());
        if (model.getSqty() != null)
            builder.setSqty(model.getSqty());
        if (model.getFillbuyamt() != null)
            builder.setFillbuyamt(model.getFillbuyamt());
        if (model.getFillsellamt() != null)
            builder.setFillsellamt(model.getFillsellamt());
        if (model.getBLQty() != null)
            builder.setBlQty(model.getBLQty());
        if (model.getToken() != null)
            builder.setToken(model.getToken());
        if (model.getSymbol() != null)
            builder.setSymbol(model.getSymbol());
        if (model.getExchangeseg() != null)
            builder.setExchangeseg(model.getExchangeseg());
        if (model.getFillbuyqty() != null)
            builder.setFillbuyqty(model.getFillbuyqty());
        if (model.getFillsellqty() != null)
            builder.setFillsellqty(model.getFillsellqty());
        if (model.getS_NetQtyPosConv() != null)
            builder.setSNetQtyPosConv(model.getS_NetQtyPosConv());
        if (model.getPosflag() != null)
            builder.setPosflag(model.getPosflag());
        if (model.getSSqrflg() != null)
            builder.setSSqrflg(model.getSSqrflg());
        if (model.getDiscQty() != null)
            builder.setDiscQty(model.getDiscQty());
        if (model.getPriceNumerator() != null)
            builder.setPriceNumerator(model.getPriceNumerator());
        if (model.getGeneralNumerator() != null)
            builder.setGeneralNumerator(model.getGeneralNumerator());
        if (model.getPriceDenomenator() != null)
            builder.setPriceDenomenator(model.getPriceDenomenator());
        if (model.getGeneralDenomenator() != null)
            builder.setGeneralDenomenator(model.getGeneralDenomenator());
        if (model.getCompanyname() != null)
            builder.setCompanyname(model.getCompanyname());
        if (model.getRealisedprofitloss() != null)
            builder.setRealisedprofitloss(model.getRealisedprofitloss());
        if (model.getUnrealisedprofitloss() != null)
            builder.setUnrealisedprofitloss(model.getUnrealisedprofitloss());
        if (model.getType() != null)
            builder.setType(model.getType());
        if (model.getUniqueKey() != null)
            builder.setUniqueKey(model.getUniqueKey());
        if (model.getOverallMtoM() != null)
            builder.setOverallMtoM(model.getOverallMtoM());
        if (model.getMultiplier() != null)
            builder.setMultiplier(model.getMultiplier());
        if (model.getInstrumentName() != null)
            builder.setInstrumentName(model.getInstrumentName());
        if (model.getCorporateAction() != null)
            builder.setCorporateAction(model.getCorporateAction());
        if (model.getPrevClose() != null)
            builder.setPrevClose(model.getPrevClose());
        if (model.getNETCalculationFlag() != null)
            builder.setNETCalculationFlag(model.getNETCalculationFlag());
        if (model.getOvrlBAvgPrc() != null)
            builder.setOvrlBAvgPrc(model.getOvrlBAvgPrc());
        if (model.getOvrlSAvgPrc() != null)
            builder.setOvrlSAvgPrc(model.getOvrlSAvgPrc());
        if (model.getOvrlBVal() != null)
            builder.setOvrlBVal(model.getOvrlBVal());
        if (model.getOvrlSVal() != null)
            builder.setOvrlSVal(model.getOvrlSVal());
        if (model.getOvrlNtVal() != null)
            builder.setOvrlNtVal(model.getOvrlNtVal());
        if (model.getOvrlBEP() != null)
            builder.setOvrlBEP(model.getOvrlBEP());
        if (model.getOvrlRlzdMtoM() != null)
            builder.setOvrlRlzdMtoM(model.getOvrlRlzdMtoM());
        if (model.getOvrlUnRlzdMtoM() != null)
            builder.setOvrlUnRlzdMtoM(model.getOvrlUnRlzdMtoM());

        // Net position fields
        if (model.getNetSellamt() != null)
            builder.setNetSellamt(model.getNetSellamt());
        if (model.getNetbuyamt() != null)
            builder.setNetbuyamt(model.getNetbuyamt());
        if (model.getNetbuyqty() != null)
            builder.setNetbuyqty(model.getNetbuyqty());
        if (model.getNetsellqty() != null)
            builder.setNetsellqty(model.getNetsellqty());
        if (model.getCFBuyavgprc() != null)
            builder.setCFBuyavgprc(model.getCFBuyavgprc());
        if (model.getCFsellavgprc() != null)
            builder.setCFsellavgprc(model.getCFsellavgprc());
        if (model.getCFbuyqty() != null)
            builder.setCFbuyqty(model.getCFbuyqty());
        if (model.getCFsellqty() != null)
            builder.setCFsellqty(model.getCFsellqty());
        if (model.getFillbuyamtCF() != null)
            builder.setFillbuyamtCF(model.getFillbuyamtCF());
        if (model.getFillsellamtCF() != null)
            builder.setFillsellamtCF(model.getFillsellamtCF());
        if (model.getActid() != null)
            builder.setActid(model.getActid());
        if (model.getNetBuyavgprc() != null)
            builder.setNetBuyavgprc(model.getNetBuyavgprc());
        if (model.getNetSellavgprc() != null)
            builder.setNetSellavgprc(model.getNetSellavgprc());
        if (model.getCFActualBAP() != null)
            builder.setCFActualBAP(model.getCFActualBAP());
        if (model.getCFActualSAP() != null)
            builder.setCFActualSAP(model.getCFActualSAP());

        return builder.build();
    }

    public OrderDetails convertOrderBookToOrderDetails(OrderDetails existing, OrderBookResponse ob) {
        if (ob == null)
            return existing;

        // Status
        existing.setOrderStatus(ob.getStatus() != null ? ob.getStatus() : ob.getOrderStatus());
        existing.setSellOrdersStatus(existing.getOrderStatus());
        existing.setBuyOrderStatus(existing.getOrderStatus());
        existing.setOrderInitialStatus(ob.getOrderInitialStatus());
        existing.setRejectedReason(ob.getRejectionReason());
        existing.setRemarks(ob.getRemarks());

        // Identifiers
        existing.setNestOrderNumber(ob.getNestOrderNumber());
        existing.setExchangeOrderId(ob.getExchangeOrderId());
        existing.setRequestId(ob.getNestRequestId());
        existing.setGuiOrderId(ob.getGuiOrderId());
        existing.setSymorderId(ob.getSyomOrderId());
        existing.setUniqueKey(ob.getUniqueKey() != null ? ob.getUniqueKey() : existing.getUniqueKey());

        // Core order details
        existing.setTradingSymbol(ob.getTradingSymbol());
        existing.setTokenNo(ob.getToken());
        existing.setAccountId(ob.getAccountId());
        existing.setUserId(ob.getUserId());
        existing.setExchange(ob.getExchangeName());
        existing.setSegment(ob.getExchangeSegmentName());
        existing.setTransactionType(ob.getTransactionType());
        existing.setProductCode(ob.getProductCode());
        existing.setPriceType(ob.getPriceType());
        existing.setOrderDuration(ob.getValidity()); // FIXED (was OrderedTime)
        existing.setCriteriaAttribute(ob.getOrderCriteria());
        existing.setCustomText(ob.getCustomText());
        existing.setOrderUserMessage(ob.getOrderUserMessage());
        existing.setOrderGenerationType(ob.getOrderGenerationType());
        existing.setDateDays(ob.getOrderValidityDate());
        existing.setReportType(ob.getReportType());

        // Quantities & Prices
        existing.setQuantity(convertStringToNumber(ob.getQuantity()));
        existing.setDisclosedQuantity(convertStringToNumber(ob.getDisclosedQuantity()));
        existing.setMinimumQuantity(convertStringToNumber(ob.getMinimumQuantity()));
        existing.setFilledQuantity(convertStringToNumber(ob.getFilledQuantity()));
        existing.setUnfilledSize(convertStringToNumber(ob.getUnfilledSize()));
        existing.setPrice(convertStringToNumber(ob.getPrice()));
        existing.setTriggerPrice(convertStringToNumber(ob.getTriggerPrice()));
        existing.setTradePrice(convertStringToNumber(ob.getAveragePrice()));

        // Instrument details
        existing.setName(ob.getScripName());
        existing.setExchangeAlgoId(ob.getAlgoId());
        existing.setExchangeAlgoCategory(ob.getAlgoCategory());
        existing.setAuctionNumber(ob.getAuctionNumber());

        // Time fields
        existing.setExchangeTimestamp(ob.getExchangeConfirmationTime());

        // Flags used for modification
        existing.setSocketFlag(SOCKET_FLAG_YES);
        existing.setModifyFlag(true);

        // Financial fields
        existing.setAvailableCash("");
        existing.setMarginUsed("");
        existing.setOrderMargin("");
        existing.setInsufficientFund("");
        existing.setMessageCode("");

        return existing;
    }

    public com.market.proto.tr.OrderStatusFeed getOrderFeedFromOrderBook(OrderDetails od, OrderBookResponse ob) {
        if (ob.getStatus().equalsIgnoreCase(STATUS_NOT_MODIFIED)) {
            return null;
        }

        return com.market.proto.tr.OrderStatusFeed.newBuilder()
                .setName(safe(od.getName()))
                .setOrderStatus(safe(od.getOrderStatus()))
                .setNestOrderNumber(safe(od.getNestOrderNumber()))
                .setFilledQuantity(safeInt(od.getFilledQuantity()))
                .setUnfilledSize(safeInt(od.getUnfilledSize()))
                .setOrderDuration(safe(od.getOrderDuration()))
                .setReportType(safe(od.getReportType()))
                .setTokenOrSymbol(safe(od.getTokenOrSymbol()))
                .setExchangeOrderId(safe(od.getExchangeOrderId()))
                .setRequestId(safe(od.getRequestId()))
                .setTradePrice(safeDouble(od.getTradePrice()))
                .setOrderGenerationType(safe(od.getOrderGenerationType()))
                .setExchangeTimestamp(safe(od.getExchangeTimestamp()))
                .setSymorderId(safe(od.getSymorderId()))
                .setTradeId(safe(od.getTradeId()))
                .setValidDate(safe(od.getValidDate()))
                .setOrderCriteria(safe(od.getOrderCriteria()))
                .setCustomText(safe(od.getCustomText()))
                .setOrderUserMessage(safe(od.getOrderUserMessage()))
                .setGuiOrderId(safe(od.getGuiOrderId()))
                .setOrderInitialStatus(safe(od.getOrderInitialStatus()))
                .setTransactionType(safe(od.getTransactionType()))
                .setAccountId(safe(od.getAccountId()))
                .setUserId(safe(od.getUserId()))
                .setQuantity(safeInt(od.getQuantity()))
                .setPrice(safeDouble(od.getPrice()))
                .setPriceType(safe(od.getPriceType()))
                .setUnfilledQuantity(safeInt(od.getUnfilledSize()))
                .setToken(safe(od.getTokenNo()))
                .setTradingSymbol(safe(od.getTradingSymbol()))
                .setDisclosedQuantity(safeInt(od.getDisclosedQuantity()))
                .setTriggerPrice(safeDouble(od.getTriggerPrice()))
                .setProductCode(safe(od.getProductCode()))
                .setUniqueKey(safe(od.getUniqueKey()))
                .setAvailableCash(safe(od.getAvailableCash()))
                .setMarginUsed(safe(od.getMarginUsed()))
                .setOrderMargin(safe(od.getOrderMargin()))
                .setInsufficientFund(safe(od.getInsufficientFund()))
                .setRejectedReasonMargin(safe(od.getRejectedReasonMargin()))
                .setOrderUniqueIdentifier(safe(od.getOrderUniqueIdentifier()))
                .setMessageCode(safe(od.getMessageCode()))
                .setE(safe(ob.getExchangeSegmentName()))
                .setTxt(safe(ob.getRejectionReason()))
                .setUsecs(safe(ob.getMicroseconds()))
                .setSsboe(safe(ob.getSecondsSinceBoe()))
                .build();

    }

    private static String safe(String v) {
        return v != null && !v.equals("--") ? v : "";
    }

    private static int safeInt(Number n) {
        return n == null ? 0 : n.intValue();
    }

    private static double safeDouble(Number n) {
        return n == null ? 0.0 : n.doubleValue();
    }

}
