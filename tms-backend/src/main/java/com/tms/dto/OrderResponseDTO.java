package com.tms.dto;

import com.tms.entity.Order;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderResponseDTO {
    private Long id;
    private String orderNo;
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
    private String status;
    private String statusText;
    private Long carrierId;
    private String carrierName;
    private String vehicleNo;
    private String driverPhone;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime actualDelivery;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    
    public static OrderResponseDTO fromEntity(Order order) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setShipperName(order.getShipperName());
        dto.setShipperPhone(order.getShipperPhone());
        dto.setShipperAddress(order.getShipperAddress());
        dto.setConsigneeName(order.getConsigneeName());
        dto.setConsigneePhone(order.getConsigneePhone());
        dto.setConsigneeAddress(order.getConsigneeAddress());
        dto.setGoodsDesc(order.getGoodsDesc());
        dto.setWeight(order.getWeight());
        dto.setVolume(order.getVolume());
        dto.setPieces(order.getPieces());
        dto.setStatus(order.getStatus());
        dto.setStatusText(getStatusText(order.getStatus()));
        dto.setCarrierId(order.getCarrierId());
        dto.setCarrierName(order.getCarrierName());
        dto.setVehicleNo(order.getVehicleNo());
        dto.setDriverPhone(order.getDriverPhone());
        dto.setEstimatedDelivery(order.getEstimatedDelivery());
        dto.setActualDelivery(order.getActualDelivery());
        dto.setRemark(order.getRemark());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        dto.setCreatedBy(order.getCreatedBy());
        return dto;
    }
    
    private static String getStatusText(String status) {
        return switch (status) {
            case "CREATED" -> "已创建";
            case "AUDITED" -> "已审核";
            case "ASSIGNED" -> "已分配";
            case "IN_TRANSIT" -> "运输中";
            case "DELIVERED" -> "已签收";
            case "REJECTED" -> "已驳回";
            default -> status;
        };
    }
}
