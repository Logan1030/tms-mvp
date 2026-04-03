package com.tms.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderUpdateDTO {
    private String shipperName;
    private String shipperPhone;
    private String shipperAddress;
    private String consigneeName;
    private String consigneePhone;
    private String consigneeAddress;
    private String goodsDesc;
    private BigDecimal weight;
    private BigDecimal volume;
    private Integer pieces;
    private String remark;
}
