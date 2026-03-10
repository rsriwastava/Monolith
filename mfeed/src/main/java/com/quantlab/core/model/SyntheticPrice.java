package com.quantlab.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SyntheticPrice {
    private String symbol;
    private String name;
    private double price;
    private long timestamp;
    private int exchangeSegment;
    private int exchangeInstrumentId;
    private Long exchangeTimestamp;
    private Long lut;
}
