package com.quantlab.core.model;

import lombok.Data;

@Data
public class TouchlineBinaryResponse {

    private int messageVersion;
    private int applicationType;
    private long tokenID;
    private long sequenceNumber;
    private int skipBytes;
    private int exchangeSegment;
    private int exchangeInstrumentId;
    private long exchangeTimestamp;
    private MarketDeptRowInfo bidMarketDeptRow;
    private MarketDeptRowInfo askMarketDeptRow;
    private long lut;
    private double LTP;
    private int ltq;
    private long totalBuyQuantity;
    private long totalSellQuantity;
    private long totalTradedQuantity;
    private double averageTradedPrice;
    private long lastTradedTime;
    private double percentChange;
    private double open;
    private double high;
    private double low;
    private double close;
    private double totalValueTraded;
    private int bbTotalBuy;
    private int bbTotalSell;
    private int bookType;
    private int marketType;
}
