package com.quantlab.core.util;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.quantlab.core.model.LoginDetails;
import com.quantlab.core.model.OrderStatusFeed;
import com.quantlab.core.model.UserType;
import com.quantlab.core.service.InteractiveService;
import okhttp3.*;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

import static com.quantlab.core.service.InteractiveService.loginDetailsMap;

@Component
public class WebSocketConnectionManager {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketConnectionManager.class);

    private final OkHttpClient client = new OkHttpClient();

    @Autowired
    @Lazy
    InteractiveService interactiveService;

    @Value("${non_cug_socket_url}")
    private String non_cug_socket_url;

    @Value("${cug_socket_url}")
    private String cug_socket_url;

    private final Map<String, WebSocket> userConnections = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Void>> connectionAcks = new ConcurrentHashMap<>();

    @Scheduled(cron = "0 00 08 * * MON-FRI")
    public void scheduleCleanUP() {
        logger.warn(
                "########################################### all user connections got cleared #############################################");
        userConnections.clear();
        connectionAcks.clear();
        loginDetailsMap.clear();
    }

    public void connectUser(LoginDetails loginDetails) {
        String url = loginDetails.getCugUser().equalsIgnoreCase(UserType.CUG.getValue()) ? cug_socket_url
                : non_cug_socket_url;
        String connectionKey = buildConnectionKey(loginDetails.getUserId(), loginDetails.getAccountiD());

        if (userConnections.containsKey(connectionKey)) {
            return;
        }

        connectionAcks.put(connectionKey, new CompletableFuture<>()); // prepare for ack

        Request request = new Request.Builder().url(url).build();
        client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                logger.info("WebSocket connected: {}", url);
                userConnections.put(connectionKey, webSocket);

                JSONObject connect = new JSONObject();
                connect.put("channel", "");
                connect.put("task", "cn");
                connect.put("acctid", loginDetails.getAccountiD());
                connect.put("user", loginDetails.getUserId());
                connect.put("token", loginDetails.getUserSeesionId());

                webSocket.send(connect.toString());
                logger.info("Sent connection handshake: {}", connect);
            }

            @Override
            public void onMessage(WebSocket webSocket, String message) {
                String decompressed = decompress(message);
                if (decompressed == null) {
                    logger.warn("Received null or unparseable message.");
                    return;
                }

                try {
                    Gson gson = new Gson();
                    List<JsonObject> responses = gson.fromJson(decompressed, new TypeToken<List<JsonObject>>() {
                    }.getType());
                    logger.info("onMessage responses = {}", responses);
                    if (responses == null || responses.isEmpty()) {
                        logger.error("Failed to parse WebSocket message: {}", decompressed);
                        return;
                    }

                    JsonObject json = responses.get(0);
                    String ak = json.has("ak") ? json.get("ak").getAsString() : null;
                    String task = json.has("task") ? json.get("task").getAsString() : null;

                    if ("ok".equalsIgnoreCase(ak) && "cn".equalsIgnoreCase(task)) {
                        logger.info("Connection acknowledged by server.");

                        // Complete the future
                        CompletableFuture<Void> future = connectionAcks.get(connectionKey);
                        if (future != null && !future.isDone()) {
                            future.complete(null);
                        }

                        // Subscribe to order status
                        JSONObject subsribeOS = new JSONObject();
                        subsribeOS.put("channel", "");
                        subsribeOS.put("task", "os");
                        subsribeOS.put("acctid", loginDetails.getAccountiD());
                        subsribeOS.put("user", loginDetails.getUserId());
                        subsribeOS.put("token", loginDetails.getUserSeesionId());
                        webSocket.send(subsribeOS.toString());

                    } else {
                        for (int i = 0; i < responses.size(); i++) {
                            boolean hasFeed = responses.get(i).get("name") != null
                                    && "osf".equalsIgnoreCase(responses.get(i).get("name").getAsString());
                            // String newName = responses.get(i).has("name") ?
                            // responses.get(i).get("name").getAsString() : null;
                            if (hasFeed) {
                                logger.info("Message :" + decompressed);
                                OrderStatusFeed orderStatusFeed = gson.fromJson(responses.get(i),
                                        OrderStatusFeed.class);
                                interactiveService.onExecutionReport(orderStatusFeed);
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.error("Failed to handle WebSocket message: {}", decompressed, e);
                }
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                logger.error("WebSocket connection failed for {}: {}", url, t.getMessage(), t);
                userConnections.remove(connectionKey);
                connectionAcks.remove(connectionKey);
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                logger.info("WebSocket closing for {}: {}", url, reason);
                userConnections.remove(connectionKey);
                connectionAcks.remove(connectionKey);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                logger.info("WebSocket closed for {}: {}", url, reason);
                userConnections.remove(connectionKey);
                connectionAcks.remove(connectionKey);
            }
        });
    }

    public void waitForConnectionAck(LoginDetails loginDetails) {
        String connectionKey = buildConnectionKey(loginDetails.getUserId(), loginDetails.getAccountiD());
        CompletableFuture<Void> future = connectionAcks.get(connectionKey);
        if (future != null) {
            try {
                future.get(5, TimeUnit.SECONDS);
                logger.info("WebSocket connection confirmed for key: {}", connectionKey);
            } catch (Exception e) {
                logger.error("Timeout or failure waiting for WebSocket acknowledgment for key: {}", connectionKey, e);
            }
        }
    }

    public void closeConnection(String accountId, String userId) {
        String connectionKey = buildConnectionKey(userId, accountId);
        WebSocket webSocket = userConnections.get(connectionKey);
        if (webSocket != null) {
            webSocket.close(1000, "User disconnected");
            userConnections.remove(connectionKey);
            connectionAcks.remove(connectionKey);
            logger.info("Closed WebSocket for key: {}", connectionKey);
        }
    }

    public boolean isUserConnected(String accountId, String userId) {
        return userConnections.containsKey(buildConnectionKey(userId, accountId));
    }

    public static String decompress(String compressedString) {
        byte[] decodedBytes = Base64.getDecoder().decode(compressedString);
        Inflater inflater = new Inflater();
        inflater.setInput(decodedBytes);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                outputStream.write(buffer, 0, count);
            }
            inflater.end();
            return outputStream.toString(StandardCharsets.UTF_8);
        } catch (DataFormatException e) {
            logger.error("Error occurred while decompressing WebSocket packet", e);
            return null;
        } catch (IOException e) {
            logger.error("IO error while decompressing WebSocket message", e);
            return null;
        }
    }

    private String buildConnectionKey(String userId, String accountId) {
        return userId + "_" + accountId;
    }
}
