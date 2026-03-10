package com.quantlab.core.model;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class MarginResponse {

    @SerializedName("stat")
    private String stat;

    @SerializedName("Available Cash")
    private String availableCash;

    @SerializedName("Margin Used")
    private String marginUsed;

    @SerializedName("Order Margin")
    private String orderMargin;

    @SerializedName("Insufficient Fund")
    private String insufficientFund;

    @SerializedName("Emsg")
    private String Emsg;
}
