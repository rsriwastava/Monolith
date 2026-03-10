package com.quantlab.core.model;


import lombok.Data;

@Data
public class WebSocketRequest {
    private String channel;
    private String task;
    private String acctid;
    private String user;
    private String token;
}
