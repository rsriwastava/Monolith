package com.quantlab.core.model;

public enum OrderStatus {
    NEW("open"),
    MODIFY_PENDING("modify pending"),
    PENDING("partial pending"),
    PENDINGTRIGGER("trigger pending"),
    PENDINGAFTER("modify after market order req received"),
    PARTIALLYFILLED("after market order req received");

// these are the order status values give by the dhani team
//    open
//    trigger pending
//    partial pending
//    after market order req received
//    modify after market order req received


    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static boolean contains(String value) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getValue().equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return value;
    }
}
