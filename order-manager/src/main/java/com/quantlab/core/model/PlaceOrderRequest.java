package com.quantlab.core.model;

import lombok.Data;

@Data
public class PlaceOrderRequest {

        private String s_prdt_ali;
        private String uid;
        private String actid;
        private String Tsym;
        private String exch;
        private String Ttranstype;
        private String Ret;
        private String prctyp;
        private String qty;
        private String discqty;
        private String MktPro;
        private String Price;
        private String TrigPrice;
        private String Pcode;
        private String DateDays;
        private String AMO;
        private String PosSquareFlg;
        private String MinQty;
        private String BrokerClient;
        private String naicCode;
        private String orderSource;
        private String userTag;
        private String Exch_Algo_Id;
        private String Exch_Algo_Category;
        private String remarks;
        private String criteriaAttribute;
        private String UniqueKey;
        private String channel;
        private String ipAddress;
        private String userAgent;
        private String appInstallID;
        private String auctionNumber;
        private String ctclId;
        private String algoId;
        private String algoCategory;
        private String strategyName;

}
