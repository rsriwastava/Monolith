package com.quantlab.core.util;

import com.market.proto.tr.PlaceOrder;
import com.market.proto.tr.PlaceOrderRequest;

import java.util.ArrayList;
import java.util.List;

public class ValidationUtil {

    // this is for the validation of PlaceOrderRequest

    // need to validate the PlaceOrderRequest object for some fields

    public static List<String> validateOrderRequest(PlaceOrderRequest request) {

        List<String> validationErrors = new ArrayList<>();
        // Validate the request fields (SignalID and TenantID)
        if (request.getSignalID() == null || request.getSignalID().isEmpty()) {
            validationErrors.add("SignalID is required and cannot be null or empty.");
        }
        if (request.getTenantID() == null || request.getTenantID().isEmpty()) {
            validationErrors.add("TenantID is required and cannot be null or empty.");
        }
        if (request.getOrdersList() == null || request.getOrdersList().isEmpty()) {
            validationErrors.add("At least one order is required in the orders list.");
        }
        if(request.getExitFlag() == null){
            validationErrors.add("ExitFlag is required and cannot be null or empty.");
        }
        if (request.getTrToken() == null || request.getTrToken().isEmpty() || request.getJSessionID() == null || request.getJSessionID().isEmpty() || request.getUserSessionID().isEmpty()) {
            validationErrors.add("TR Token, JSessionID and UserSessionID are required and cannot be null or empty.");
        }


        // Validate each individual PlaceOrder in the orders list
        if (request.getOrdersList() != null) {
            for (PlaceOrder order : request.getOrdersList()) {


                // Validate NoLots
                if (order.getNoLots() <= 0) {
                    validationErrors.add("NoLots must be greater than 0.");
                }

                // Validate LotSize
                if (order.getLotSize() <= 0) {
                    validationErrors.add("LotSize must be greater than 0.");
                }

            }
        }
        return validationErrors;
    }

}
