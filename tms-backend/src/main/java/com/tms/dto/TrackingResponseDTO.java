package com.tms.dto;

import com.tms.entity.Tracking;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TrackingResponseDTO {
    private Long id;
    private Long orderId;
    private String status;
    private String statusText;
    private String location;
    private String description;
    private String operator;
    private LocalDateTime operateTime;
    private LocalDateTime createTime;

    public static TrackingResponseDTO fromEntity(Tracking tracking) {
        TrackingResponseDTO dto = new TrackingResponseDTO();
        dto.setId(tracking.getId());
        dto.setOrderId(tracking.getOrderId());
        dto.setStatus(tracking.getStatus());
        dto.setStatusText(getStatusText(tracking.getStatus()));
        dto.setLocation(tracking.getLocation());
        dto.setDescription(tracking.getDescription());
        dto.setOperator(tracking.getOperator());
        dto.setOperateTime(tracking.getOperateTime());
        dto.setCreateTime(tracking.getCreateTime());
        return dto;
    }

    private static String getStatusText(String status) {
        return switch (status) {
            case "CREATED" -> "订单创建";
            case "AUDITED" -> "审核通过";
            case "REJECTED" -> "审核驳回";
            case "ASSIGNED" -> "已分配运力";
            case "IN_TRANSIT" -> "运输中";
            case "DELIVERED" -> "已签收";
            default -> status;
        };
    }
}
