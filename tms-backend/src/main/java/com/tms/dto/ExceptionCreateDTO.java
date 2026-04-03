package com.tms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ExceptionCreateDTO {
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    @NotNull(message = "异常类型不能为空")
    private String exceptionType;
    
    private String description;
}
