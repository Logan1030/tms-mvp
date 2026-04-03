package com.tms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderCreateDTO {
    
    @NotBlank(message = "发货人姓名不能为空")
    private String shipperName;
    
    private String shipperPhone;
    private String shipperAddress;
    
    @NotBlank(message = "收货人姓名不能为空")
    private String consigneeName;
    
    private String consigneePhone;
    private String consigneeAddress;
    private String goodsDesc;
    private BigDecimal weight;
    private BigDecimal volume;
    private Integer pieces;
    private String remark;
    private String createdBy;
}
