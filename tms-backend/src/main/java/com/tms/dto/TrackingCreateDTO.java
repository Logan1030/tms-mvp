package com.tms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TrackingCreateDTO {

    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    @NotBlank(message = "状态不能为空")
    private String status;

    private String location;

    private String description;

    private String operator;

    @NotNull(message = "操作时间不能为空")
    private LocalDateTime operateTime;
}
