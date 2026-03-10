package com.quantlab.core.model;

import lombok.Data;
import com.google.gson.annotations.SerializedName;
import java.util.List;


@Data
public class OrderBookRequest {

    @SerializedName("uid")
    private String userId;

    @SerializedName("s_prdt_ali")
    private String productAlias;

    @SerializedName("fromTime")
    private String fromTime;

    /**
     * filterOn is expected to be a JSON array of filter criteria:
     * - 0th index = Order status filter (e.g., ["open", ""], ["cancelled", ""], ["complete", ""])
     * - 1st index = Product filter (e.g., ["", "BO,CO"]) -- comma separated for multiple products
     */
    @SerializedName("filterOn")
    private List<List<String>> filterOn;

}
