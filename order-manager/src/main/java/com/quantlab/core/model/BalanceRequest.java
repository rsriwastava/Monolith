package com.quantlab.core.model;

import lombok.Data;

@Data
public class BalanceRequest {
    private String actid = "";
    private String uid = "";
    private String segment = "";
    private String product = "";
    private String exchange = "";
    private String s_prdt_ali = "";
}
