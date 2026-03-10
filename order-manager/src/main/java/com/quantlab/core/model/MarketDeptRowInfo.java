package com.quantlab.core.model;

import lombok.Getter;
import lombok.Setter;

import java.nio.ByteBuffer;

public class MarketDeptRowInfo {

    private int size;
    @Setter
    @Getter
    private double rowPrice;
    @Getter
    private int totalOrders;
    @Setter
    @Getter
    private short backMarketMakerFlag;
    private ByteBuffer reader; // Assuming you have a ByteReader class similar to the one used earlier
    private int count;

    public MarketDeptRowInfo(){}
    public MarketDeptRowInfo(ByteBuffer reader, int count) {
        this.reader = reader;
        this.count = count;
    }

    public int deserialize(ByteBuffer reader, int count) {
        size = this.reader.getInt();
        this.count += 4;

        rowPrice = this.reader.getDouble(); // Assuming readUInt64 reads 8 bytes
        this.count += 8;

        totalOrders = this.reader.getInt();
        this.count += 4;

        backMarketMakerFlag = this.reader.getShort();
        this.count += 2;

        System.out.println("size: " + size + ", rowPrice: " + rowPrice +
                ", totalOrders: " + totalOrders +
                ", backMarketMakerFlag: " + backMarketMakerFlag);

        return this.count;
    }

}
