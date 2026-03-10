package com.quantlab.core.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModifyOrderRequest {


    private String uid;
    private String Actid;
    private String Exchangeseg;
    private String Tsym;
    private String Nstordno;
    private String Transtype;
    private String Prctype;
    private String Price;
    private String Qty;
    private String Dscqty;
    private String Trgprc;
    private String Validity;
    private String Filledqty;
    private String Pcode;
    private String Mktpro;
    private String DateDays;
    private String s_prdt_ali;
    // Optional fields
    @JsonProperty("criteriaAttribute" )
    private String criteriaAttribute;
    private String orderSource;
    private String channel;
    private String ipAddress;
    private String userAgent;
    private String appInstallID;
}
