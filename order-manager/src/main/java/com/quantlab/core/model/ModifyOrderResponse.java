package com.quantlab.core.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ModifyOrderResponse {

    private String stat;
    private String Result;
    private String orderCriteria;
    private String Emsg;
    private String orderId;

}
