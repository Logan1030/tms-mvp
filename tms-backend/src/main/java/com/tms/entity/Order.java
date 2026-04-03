package com.tms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tms_order")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_no", unique = true, length = 32)
    private String orderNo;
    
    @Column(name = "shipper_name", nullable = false, length = 100)
    private String shipperName;
    
    @Column(name = "shipper_phone", length = 20)
    private String shipperPhone;
    
    @Column(name = "shipper_address", length = 255)
    private String shipperAddress;
    
    @Column(name = "consignee_name", nullable = false, length = 100)
    private String consigneeName;
    
    @Column(name = "consignee_phone", length = 20)
    private String consigneePhone;
    
    @Column(name = "consignee_address", length = 255)
    private String consigneeAddress;
    
    @Column(name = "goods_desc", length = 500)
    private String goodsDesc;
    
    @Column(name = "weight", precision = 10, scale = 2)
    private BigDecimal weight;
    
    @Column(name = "volume", precision = 10, scale = 3)
    private BigDecimal volume;
    
    @Column(name = "pieces")
    private Integer pieces = 1;
    
    @Column(name = "status", length = 20)
    private String status = "CREATED";
    
    @Column(name = "carrier_id")
    private Long carrierId;
    
    @Column(name = "carrier_name", length = 100)
    private String carrierName;
    
    @Column(name = "vehicle_no", length = 50)
    private String vehicleNo;
    
    @Column(name = "driver_phone", length = 20)
    private String driverPhone;
    
    @Column(name = "estimated_delivery")
    private LocalDateTime estimatedDelivery;
    
    @Column(name = "actual_delivery")
    private LocalDateTime actualDelivery;
    
    @Column(name = "remark", length = 500)
    private String remark;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", length = 50)
    private String createdBy;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
