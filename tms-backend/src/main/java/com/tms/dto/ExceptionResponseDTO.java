package com.tms.dto;

import com.tms.entity.OrderException;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ExceptionResponseDTO {
    private Long id;
    private Long orderId;
    private String orderNo;
    private String exceptionType;
    private String exceptionTypeText;
    private String description;
    private String status;
    private String statusText;
    private String handler;
    private String handleResult;
    private LocalDateTime handleTime;
    private LocalDateTime createdAt;
    
    public static ExceptionResponseDTO fromEntity(OrderException e) {
        ExceptionResponseDTO dto = new ExceptionResponseDTO();
        dto.setId(e.getId());
        dto.setOrderId(e.getOrderId());
        dto.setExceptionType(e.getExceptionType());
        dto.setExceptionTypeText(getExceptionTypeText(e.getExceptionType()));
        dto.setDescription(e.getDescription());
        dto.setStatus(e.getStatus());
        dto.setStatusText("RESOLVED".equals(e.getStatus()) ? "已处理" : "待处理");
        dto.setHandler(e.getHandler());
        dto.setHandleResult(e.getHandleResult());
        dto.setHandleTime(e.getHandleTime());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }
    
    private static String getExceptionTypeText(String type) {
        return switch (type) {
            case "DAMAGE" -> "货物损坏";
            case "RETAIN" -> "滞留";
            case "REJECT" -> "拒收";
            case "OTHER" -> "其他";
            default -> type;
        };
    }
}
