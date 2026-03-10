package com.quantlab.core.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OSFMapper {

    private String name;
    private String orderStatus;
    private String nestOrderNumber;
    private Integer filledQuantity;
    private Integer unfilledSize;
    private String orderDuration;
    private String reportType;
    private String tokenOrSymbol;
    private String exchangeOrderId;
    private String requestId;
    private Double tradePrice;
    private String orderGenerationType;
    private String exchangeTimestamp;
    private String symorderId;
    private String tradeId;
    private String validDate;
    private String orderCriteria;
    private String customText;
    private String orderUserMessage;
    private String guiOrderId;
    private String orderInitialStatus;
    private String transactionType;
    private String accountId;
    private String userId;
    private Integer quantity;
    private Double price;
    private String priceType;
    private Integer unfilledQuantity;
    private String token;
    private String tradingSymbol;
    private Integer disclosedQuantity;
    private Double triggerPrice;
    private String productCode;
    private String symOrderId;
    private String uniqueKey;
    private String availableCash;
    private String marginUsed;
    private String orderMargin;
    private String insufficientFund;
    private String rejectedReasonMargin;
    private String orderUniqueIdentifier;
    private String messageCode;
    private String e;
    private String txt;
    private Long usecs;
    private Long ssboe;

}
