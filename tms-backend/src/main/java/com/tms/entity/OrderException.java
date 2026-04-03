package com.tms.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tms_order_exception")
public class OrderException {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    
    @Column(name = "exception_type", nullable = false, length = 50)
    private String exceptionType;
    
    @Column(name = "description", length = 500)
    private String description;
    
    @Column(name = "status", length = 20)
    private String status = "PENDING";
    
    @Column(name = "handler", length = 50)
    private String handler;
    
    @Column(name = "handle_result", length = 500)
    private String handleResult;
    
    @Column(name = "handle_time")
    private LocalDateTime handleTime;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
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
