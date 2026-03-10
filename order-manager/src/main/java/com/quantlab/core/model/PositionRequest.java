package com.quantlab.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PositionRequest {
    private String uid;           // User ID (Mandatory)
    private String actid;         // Account ID (Mandatory)
    private String type;          // "DAY" or "NET" (Mandatory)
    private String s_prdt_ali;    // Product alias (Mandatory)
    private String exchange;      // Optional: Exchange filter
    private String token;         // Optional: Token filter
}
