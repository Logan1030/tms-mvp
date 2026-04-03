package com.tms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderAuditDTO {

    @NotBlank(message = "审核动作不能为空")
    private String action; // PASS 或 REJECT

    private String reason; // 驳回原因
}
