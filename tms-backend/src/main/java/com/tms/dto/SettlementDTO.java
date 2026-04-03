package com.tms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SettlementDTO {
    private Long totalOrders;
    private BigDecimal totalFreight;
    private BigDecimal avgFreight;
    private List<CarrierSettlement> carrierStats;
}
