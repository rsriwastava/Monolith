package com.quantlab.core.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.quantlab.core.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TrService {

    public static Logger logger = LoggerFactory.getLogger(TrService.class);

    @Autowired
    private RestTemplate restTemplate;

    Gson gson = new GsonBuilder().serializeNulls().create();

    @Value("${non_cug_url}")
    private String non_cug_url;
    @Value("${cug_url}")
    private String cug_url;
    @Value("${checkMargin}")
    private String marginCheck;
    @Value("${placeOrder}")
    private String placeOrder;
    @Value("${modifyOrder}")
    private String modifyOrder;

    @Value("${position}")
    private String position;
    @Value("${balance}")
    private String balance;

    @Value("${orderBook}")
    private String orderBook;

    public PlaceOrderResponse placeOrder(PlaceOrderRequest placeOrderRequest, LoginDetails loginDetails) {
        try {
            String baseUrl = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_url
                    : non_cug_url;
            String payload = gson.toJson(placeOrderRequest);

            String jData = URLEncoder.encode(payload, StandardCharsets.UTF_8);
            String jKey = URLEncoder.encode(loginDetails.getTrToken(), StandardCharsets.UTF_8);
            String jsessionId = loginDetails.getJSessionId();

            String urlString = baseUrl + placeOrder
                    + "?jData=" + jData
                    + "&jKey=" + jKey
                    + "&jsessionid=" + jsessionId;

            System.out.println("---- PLACE ORDER ----");
            System.out.println("URL: " + urlString);
            System.out.println("Payload: " + payload);

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            // conn.setRequestProperty("Content-Type", "application/json");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(0);
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            logger.info("place order Response Code: " + responseCode);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }

                logger.info("place order Response Body: " + response.toString());
                return gson.fromJson(response.toString(), PlaceOrderResponse.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public ModifyOrderResponse ModifyOrder(ModifyOrderRequest modifyOrderRequest, LoginDetails loginDetails) {
        try {
            String baseUrl = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_url
                    : non_cug_url;
            String payload = gson.toJson(modifyOrderRequest);

            String jData = URLEncoder.encode(payload, StandardCharsets.UTF_8);
            String jKey = URLEncoder.encode(loginDetails.getTrToken(), StandardCharsets.UTF_8);
            String jsessionId = loginDetails.getJSessionId();

            String urlString = baseUrl + modifyOrder
                    + "?jData=" + jData
                    + "&jKey=" + jKey
                    + "&jsessionid=" + jsessionId;

            logger.info("---- MODIFY ORDER ----");
            logger.info("URL: " + urlString);
            logger.info("Payload: " + payload);

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            // conn.setRequestProperty("Content-Type", "application/json");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(0);
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            logger.info("Modify order Response Code: " + responseCode);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }

                logger.info("Modify order Response Body: " + response.toString());
                ModifyOrderResponse newReasponse = gson.fromJson(response.toString(), ModifyOrderResponse.class);
                logger.info("Modify Order Response: " + newReasponse);
                newReasponse.setOrderId(modifyOrderRequest.getNstordno());
                return newReasponse;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public MarginResponse getMarginDetails(MarginRequest marginRequest, LoginDetails loginDetails) {
        try {
            String baseUrl = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_url
                    : non_cug_url;
            String payload = gson.toJson(marginRequest);

            String jData = URLEncoder.encode(payload, StandardCharsets.UTF_8);
            String jKey = URLEncoder.encode(loginDetails.getTrToken(), StandardCharsets.UTF_8);
            String jsessionId = loginDetails.getJSessionId();

            String urlString = baseUrl + marginCheck
                    + "?jData=" + jData
                    + "&jKey=" + jKey
                    + "&jsessionid=" + jsessionId;

            logger.info("---- MARGIN DETAILS ----");
            logger.info("URL: " + urlString);
            logger.info("Payload: " + payload);

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            // conn.setRequestProperty("Content-Type", "application/json");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(0);
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            logger.info("Response Code: " + responseCode);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }

                logger.info("Response Body: " + response.toString());
                return gson.fromJson(response.toString(), MarginResponse.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<PositionResponse> getPositonData(LoginDetails loginDetails) {
        try {
            String baseUrl = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_url
                    : non_cug_url;
            PositionRequest request = new PositionRequest();
            request.setActid(loginDetails.getAccountiD());
            request.setS_prdt_ali(loginDetails.getProductAlias());
            request.setUid(loginDetails.getUserId());
            request.setType("DAY");
            String payload = gson.toJson(request);
            String jData = URLEncoder.encode(payload, StandardCharsets.UTF_8);
            String jKey = URLEncoder.encode(loginDetails.getTrToken(), StandardCharsets.UTF_8);
            String jsessionId = loginDetails.getJSessionId();
            String urlString = baseUrl + position
                    + "?jData=" + jData
                    + "&jKey=" + jKey
                    + "&jsessionid=" + jsessionId;

            logger.info("---- Position DETAILS ----");
            logger.info("URL: " + urlString);
            logger.info("Payload: " + payload);

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(0);
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            logger.info("getPositonData Response Code: " + responseCode);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                logger.info("getPositonData Response Body: " + response.toString());
                Gson gson = new Gson();
                JsonObject jsonObject = gson.fromJson(response.toString(), JsonObject.class);
                String status = jsonObject.get("stat").getAsString();
                if ("Ok".equalsIgnoreCase(status)) {
                    com.google.gson.JsonArray dataArray = jsonObject.getAsJsonArray("data");
                    Type listType = new TypeToken<List<PositionResponse>>() {
                    }.getType();
                    // Deserialize the JSON array into a List of PositionResponse objects
                    logger.info("Position data fetched successfully.");
                    // logger.info("Position data size: " + dataArray.size());
                    // logger.info("Position data: " + dataArray.toString());
                    return gson.fromJson(dataArray, listType);
                }
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public UserBalanceResponse getUserBalance(LoginDetails loginDetails) {
        try {
            BalanceRequest balanceRequest = createBalanceRequest(loginDetails);
            String baseUrl = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_url
                    : non_cug_url;
            String payload = gson.toJson(balanceRequest);
            String jData = URLEncoder.encode(payload, StandardCharsets.UTF_8);
            String jKey = URLEncoder.encode(loginDetails.getTrToken(), StandardCharsets.UTF_8);
            if (jKey == null || jKey.isEmpty()) {
                logger.error("### getUserBalance jKey is null or empty for userId: {}", loginDetails.getUserId());
                return null;
            }
            String urlString = baseUrl + balance
                    + "?jData=" + jData
                    + "&jKey=" + jKey;
            logger.info("---- PLACE ORDER ---- [URL: {}] [Payload: {}]", urlString, payload);
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            // conn.setRequestProperty("Content-Type", "application/json");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(0);
                os.flush();
            }
            int responseCode = conn.getResponseCode();
            logger.info("### getUserBalance Response Code: " + responseCode);
            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                UserBalanceResponse balanceResponse = gson.fromJson(response.toString(), UserBalanceResponse.class);
                if (balanceResponse == null || balanceResponse.getNetcashavailable() == null) {
                    logger.error("### getUserBalance Error Response Body: " + response.toString());
                }
                return balanceResponse;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private BalanceRequest createBalanceRequest(LoginDetails loginDetails) {
        BalanceRequest balanceRequest = new BalanceRequest();
        balanceRequest.setActid(loginDetails.getUserId());
        balanceRequest.setUid(loginDetails.getUserId());
        balanceRequest.setSegment("ALL");
        return balanceRequest;
    }

    public List<OrderBookResponse> getOrderBookData(LoginDetails loginDetails) {
        try {
            String baseUrl = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_url
                    : non_cug_url;
            OrderBookRequest request = new OrderBookRequest();
            request.setProductAlias(loginDetails.getProductAlias());
            request.setUserId(loginDetails.getUserId());
            String payload = new GsonBuilder().create().toJson(request);
            String jData = URLEncoder.encode(payload, StandardCharsets.UTF_8);
            String jKey = URLEncoder.encode(loginDetails.getTrToken(), StandardCharsets.UTF_8);
            String jsessionId = loginDetails.getJSessionId();
            String urlString = baseUrl + orderBook
                    + "?jData=" + jData
                    + "&jKey=" + jKey
                    + "&jsessionid=" + jsessionId;

            logger.info("---- orderBook DETAILS ---- URL: {} | Payload: {}", urlString, payload);

            URL url = new URL(urlString);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(0);
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            logger.info("getOrderBook DataResponse Code: " + responseCode);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                // logger.info("getOrderBookData Response Body: " + response.toString());
                if (response.toString().contains("\"stat\":\"Not_Ok\"")) {
                    logger.info("getOrderBookData Response Body: " + response.toString());
                    return null;
                }

                Gson gson = new Gson();
                JsonArray jsonArray = gson.fromJson(response.toString(), JsonArray.class);
                Type listType = new TypeToken<List<OrderBookResponse>>() {
                }.getType();
                List<OrderBookResponse> orderBookResponseList = gson.fromJson(jsonArray, listType);

                return orderBookResponseList;
            }
        } catch (Exception e) {
            logger.error("Error in getOrderBookData, login details = {} | , ", loginDetails.toString(), e);
        }
        return null;
    }

}
