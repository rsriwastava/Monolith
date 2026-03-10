package com.quantlab.core.model;

import lombok.Data;

import java.util.List;

@Data
public class HolidayMarketData {
    private List<String> holiday;
    private List<String> working;
}