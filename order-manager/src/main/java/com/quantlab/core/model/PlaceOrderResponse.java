package com.quantlab.core.model;


import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class PlaceOrderResponse {
    @SerializedName("stat")
    private String stat;

    @SerializedName("NOrdNo")
    private String orderNumber;

    @SerializedName("orderCriteria")
    private String orderCriteria ;

    @SerializedName("customText")
    private String customText;

    @SerializedName("Emsg")
    private String Emsg;

}
