package com.tms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarrierSettlement {
    private Long carrierId;
    private String carrierName;
    private Long orderCount;
    private BigDecimal totalFreight;
}
