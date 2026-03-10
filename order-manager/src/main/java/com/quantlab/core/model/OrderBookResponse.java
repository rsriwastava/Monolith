package com.quantlab.core.model;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

@Data
public class OrderBookResponse {

    @SerializedName("stat")
    private String stat;

    @SerializedName("Exseg")
    private String exchangeSegmentName;

    @SerializedName("Trsym")
    private String tradingSymbol;

    @SerializedName("Nstordno")
    private String nestOrderNumber;

    @SerializedName("Prc")
    private String price;

    @SerializedName("Qty")
    private String quantity;

    @SerializedName("Dscqty")
    private String disclosedQuantity;

    @SerializedName("Trgprc")
    private String triggerPrice;

    @SerializedName("Validity")
    private String validity;

    @SerializedName("Scripname")
    private String scripName;

    @SerializedName("Sym")
    private String symbol;

    @SerializedName("Status")
    private String status;

    @SerializedName("Fillshares")
    private String filledQuantity;

    @SerializedName("ExpDate")
    private String expiryDate;

    @SerializedName("Ordvaldate")
    private String orderValidityDate;

    @SerializedName("Pcode")
    private String productCode;

    @SerializedName("Avgprc")
    private String averagePrice;

    @SerializedName("Unfilledsize")
    private String unfilledSize;

    @SerializedName("ExchOrdID")
    private String exchangeOrderId;

    @SerializedName("RejReason")
    private String rejectionReason;

    @SerializedName("ExchConfrmtime")
    private String exchangeConfirmationTime;

    @SerializedName("Mktpro")
    private String marketProtection;

    @SerializedName("Cancelqty")
    private String cancelledQuantity;

    @SerializedName("Trantype")
    private String transactionType;

    @SerializedName("Prctype")
    private String priceType;

    @SerializedName("OriginalPrctype")
    private String originalPriceType;

    @SerializedName("Exchange")
    private String exchangeName;

    @SerializedName("ticksize")
    private String tickSize;

    @SerializedName("decprec")
    private String decimalPrecision;

    @SerializedName("multiplier")
    private String multiplier;

    @SerializedName("bqty")
    private String bqty;

    @SerializedName("mpro")
    private String marketProtectionFlag;

    @SerializedName("token")
    private String token;

    @SerializedName("noMktPro")
    private String noMarketProtectionFlag;

    @SerializedName("defmktproval")
    private String defaultMarketProtectionValue;

    @SerializedName("RequestID")
    private String nestRequestId;

    @SerializedName("SyomOrderId")
    private String syomOrderId;

    @SerializedName("RefLmtPrice")
    private String referenceLimitPrice;

    @SerializedName("COPercentage")
    private String coverOrderPercentage;

    @SerializedName("InstName")
    private String instrumentName;

    @SerializedName("ExpSsbDate")
    private String expirySsbDate;

    @SerializedName("discQtyPerc")
    private String discloseQuantityPercentage;

    @SerializedName("Minqty")
    private String minimumQuantity;

    @SerializedName("BrokerClient")
    private String brokerClient;

    @SerializedName("user")
    private String userId;

    @SerializedName("accountId")
    private String accountId;

    @SerializedName("PriceNumerator")
    private String priceNumerator;

    @SerializedName("GeneralNumerator")
    private String generalNumerator;

    @SerializedName("PriceDenomenator")
    private String priceDenominator;

    @SerializedName("GeneralDenomenator")
    private String generalDenominator;

    @SerializedName("series")
    private String series;

    @SerializedName("orderentrytime")
    private String orderEntryTime;

    @SerializedName("ordergenerationtype")
    private String orderGenerationType;

    @SerializedName("sipindicator")
    private String sipIndicator;

    @SerializedName("ordersource")
    private String orderSource;

    @SerializedName("remarks")
    private String remarks;

    @SerializedName("marketprotectionpercentage")
    private String marketProtectionPercentage;

    @SerializedName("reporttype")
    private String reportType;

    @SerializedName("iSinceBOE")
    private String secondsSinceBoe;

    @SerializedName("usecs")
    private String microseconds;

    @SerializedName("modifiedBy")
    private String modifiedBy;

    @SerializedName("optionType")
    private String optionType;

    @SerializedName("strikePrice")
    private String strikePrice; 

    @SerializedName("Usercomments")
    private String userComments;

    @SerializedName("AlgoID")
    private String algoId;

    @SerializedName("AlgoCategory")
    private String algoCategory;

    @SerializedName("panNo")
    private String panNo;

    @SerializedName("OrderedTime")
    private String orderedTime;

    @SerializedName("customText")
    private String customText;

    @SerializedName("orderCriteria")
    private String orderCriteria;

    @SerializedName("exchangeuserinfo")
    private String exchangeUserInfo;

    @SerializedName("OrderUserMessage")
    private String orderUserMessage;

    @SerializedName("orderAuthStatus")
    private String orderAuthStatus;

    @SerializedName("guiOrderId")
    private String guiOrderId;

    @SerializedName("triggerid")
    private String triggerId;

    @SerializedName("UniqueKey")
    private String uniqueKey;

    @SerializedName("sip_sequence_number")
    private String sipSequenceNumber;

    @SerializedName("orderInitialStatus")
    private String orderInitialStatus;

    @SerializedName("auctionNumber")
    private String auctionNumber;

    @SerializedName("basketId")
    private String basketId;

    @SerializedName("waveId")
    private String waveId;

    @SerializedName("lineId")
    private String lineId;

    @SerializedName("algoName")
    private String algoName;

    @SerializedName("startTime")
    private String startTime;

    @SerializedName("orderStatus")
    private String orderStatus;

    @SerializedName("endTime")
    private String endTime;
}
