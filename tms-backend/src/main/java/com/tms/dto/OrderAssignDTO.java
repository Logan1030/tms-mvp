package com.tms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderAssignDTO {

    @NotNull(message = "承运商ID不能为空")
    private Long carrierId;

    @NotBlank(message = "承运商名称不能为空")
    private String carrierName;

    private String vehicleNo;
}
