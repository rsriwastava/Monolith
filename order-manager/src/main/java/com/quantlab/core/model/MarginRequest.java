package com.quantlab.core.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import com.google.gson.annotations.SerializedName;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarginRequest {

        @SerializedName("actid")
        private String actid;

        @SerializedName("uid")
        private String uid;

        @SerializedName("brokname")
        private String brokname;

        @SerializedName("exch")
        private String exch;

        @SerializedName("segment")
        private String segment;

        @SerializedName("TokenNo")
        private String tokenNo;

        @SerializedName("Pcode")
        private String pcode;

        @SerializedName("branchid")
        private String branchid;

        @SerializedName("Price")
        private String price;

        @SerializedName("qty")
        private String qty;

        @SerializedName("Ttranstype")
        private String ttranstype;

        @SerializedName("prctyp")
        private String prctyp;

        @SerializedName("TrigPrice")
        private String trigPrice;

        @SerializedName("SqrOffAbsOrticks")
        private String sqrOffAbsOrticks;

        @SerializedName("SqrOffvalue")
        private String sqrOffvalue;

        @SerializedName("SLAbsOrticks")
        private String slAbsOrticks;

        @SerializedName("SLvalue")
        private String slvalue;

        @SerializedName("tSLticks")
        private String tSLticks;

        @SerializedName("trailingSL")
        private String trailingSL;


}
