package com.sf.xts.api.sdk.main.api;

import java.io.IOException;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sf.xts.api.sdk.ConfigurationProvider;

public class RequestHandler {

    private static final Logger logger = LoggerFactory.getLogger(RequestHandler.class);
    private final HttpClient httpClient;

    public RequestHandler() {
        this.httpClient = HttpClientBuilder.create()
            .setSSLSocketFactory(ConfigurationProvider.sslSocketFactory)
            .build();
    }

    String processPostHttpRequest(HttpPost request, JSONObject data, String requestName) {
        logger.info("POST {} REQUEST: {}", requestName, request);
        HttpResponse response = null;
        String content = null;
        try {
            request.addHeader("content-type", "application/json");
            request.setEntity(new StringEntity(data.toString()));
            addAuthorizationHeader(request);
            response = httpClient.execute(request);
            content = EntityUtils.toString(response.getEntity());
            new CheckResponse().check(response);
            logger.info("POST {} RESPONSE: {}", requestName, content);
        } catch (IOException e) {
            logger.error("IO error during POST {}: {}", requestName, e.getMessage(), e);
        } catch (APIException e) {
            logger.error("API error during POST {}: {}", requestName, e.getMessage(), e);
        }
        return content;
    }

    String processPostHttpRequest(HttpPost request, String requestName, StringEntity entity) {
        logger.info("POST {} REQUEST: {}", requestName, request);
        HttpResponse response = null;
        String content = null;

        try {
            request.addHeader("content-type", "application/json");
            request.setEntity(entity);
            addAuthorizationHeader(request);
            response = httpClient.execute(request);
            HttpEntity httpEntity = new CheckResponse().check(response);
            content = EntityUtils.toString(httpEntity);
            logger.info("POST {} RESPONSE: {}", requestName, content);
        } catch (IOException e) {
            logger.error("IO error during POST {}: {}", requestName, e.getMessage(), e);
        } catch (APIException e) {
            logger.error("API error during POST {}: {}", requestName, e.getMessage(), e);
        }
        return content;
    }

    String processGettHttpRequest(HttpGet request, String requestName) {
        logger.info("GET {} REQUEST: {}", requestName, request);
        request.addHeader("content-type", "application/json");
        addAuthorizationHeader(request);
        HttpResponse response = null;
        String content = null;
        try {
            response = httpClient.execute(request);
            HttpEntity entity = new CheckResponse().check(response);
            content = EntityUtils.toString(entity);
            logger.info("GET {} RESPONSE: {}", requestName, content);
        } catch (IOException e) {
            logger.error("IO error during GET {}: {}", requestName, e.getMessage(), e);
        } catch (APIException e) {
            logger.error("API error during GET {}: {}", requestName, e.getMessage(), e);
        }
        return content;
    }

    String processPutHttpRequest(HttpPut request, JSONObject data, String requestName) {
        logger.info("PUT {} REQUEST: {}", requestName, request);
        request.addHeader("content-type", "application/json");
        String content = null;
        addAuthorizationHeader(request);
        HttpResponse response = null;

        try {
            request.setEntity(new StringEntity(data.toString()));
            response = httpClient.execute(request);
            HttpEntity entity = new CheckResponse().check(response);
            content = EntityUtils.toString(entity);
            logger.info("PUT {} RESPONSE: {}", requestName, content);
        } catch (IOException e) {
            logger.error("IO error during PUT {}: {}", requestName, e.getMessage(), e);
        } catch (APIException e) {
            logger.error("API error during PUT {}: {}", requestName, e.getMessage(), e);
        }
        return content;
    }

    String processDeleteHttpRequest(HttpDelete request, String requestName) {
        logger.info("DELETE {} REQUEST: {}", requestName, request);
        request.addHeader("content-type", "application/json");
        addAuthorizationHeader(request);
        HttpResponse response = null;
        String content = null;
        try {
            response = httpClient.execute(request);
            HttpEntity entity = new CheckResponse().check(response);
            content = EntityUtils.toString(entity);
            logger.info("DELETE {} RESPONSE: {}", requestName, content);
        } catch (IOException e) {
            logger.error("IO error during DELETE {}: {}", requestName, e.getMessage(), e);
        } catch (APIException e) {
            logger.error("API error during DELETE {}: {}", requestName, e.getMessage(), e);
        }
        return content;
    }

    /**
     * Add authorization header based on request type.
     */
    private void addAuthorizationHeader(org.apache.http.client.methods.HttpRequestBase request) {
        String uri = request.getURI().toString();
        if (uri.contains("marketdata") && MarketdataClient.authToken != null) {
            request.addHeader("authorization", MarketdataClient.authToken);
        } else if (InteractiveClient.authToken != null) {
            request.addHeader("authorization", InteractiveClient.authToken);
        }
    }
}
