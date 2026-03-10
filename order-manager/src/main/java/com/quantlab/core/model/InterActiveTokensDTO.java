package com.quantlab.core.model;

import lombok.Data;

@Data
public class InterActiveTokensDTO {
    private String clientId;
    private String token;
    private String userSessionId;
    private String jSessionId;
}