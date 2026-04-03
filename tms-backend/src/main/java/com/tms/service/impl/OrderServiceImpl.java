package com.tms.service.impl;

import com.tms.dto.OrderAuditDTO;
import com.tms.dto.OrderAssignDTO;
import com.tms.dto.OrderCreateDTO;
import com.tms.dto.OrderResponseDTO;
import com.tms.dto.OrderUpdateDTO;
import com.tms.dto.SignConfirmDTO;
import com.tms.entity.Order;
import com.tms.repository.OrderRepository;
import com.tms.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderRepository orderRepository;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    
    @Override
    public Page<OrderResponseDTO> listOrders(String status, Pageable pageable) {
        Page<Order> orders;
        if (status == null || status.isEmpty() || "ALL".equalsIgnoreCase(status)) {
            orders = orderRepository.findAll(pageable);
        } else {
            orders = orderRepository.findByStatus(status, pageable);
        }
        return orders.map(OrderResponseDTO::fromEntity);
    }
    
    @Override
    public OrderResponseDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在, id: " + id));
        return OrderResponseDTO.fromEntity(order);
    }
    
    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderCreateDTO dto) {
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setShipperName(dto.getShipperName());
        order.setShipperPhone(dto.getShipperPhone());
        order.setShipperAddress(dto.getShipperAddress());
        order.setConsigneeName(dto.getConsigneeName());
        order.setConsigneePhone(dto.getConsigneePhone());
        order.setConsigneeAddress(dto.getConsigneeAddress());
        order.setGoodsDesc(dto.getGoodsDesc());
        order.setWeight(dto.getWeight());
        order.setVolume(dto.getVolume());
        order.setPieces(dto.getPieces() != null ? dto.getPieces() : 1);
        order.setRemark(dto.getRemark());
        order.setStatus("CREATED");
        order.setCreatedBy(dto.getCreatedBy());
        
        Order savedOrder = orderRepository.save(order);
        log.info("创建订单成功: {}", savedOrder.getOrderNo());
        return OrderResponseDTO.fromEntity(savedOrder);
    }
    
    @Override
    @Transactional
    public OrderResponseDTO updateOrder(Long id, OrderUpdateDTO dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在, id: " + id));
        
        if (dto.getShipperName() != null) order.setShipperName(dto.getShipperName());
        if (dto.getShipperPhone() != null) order.setShipperPhone(dto.getShipperPhone());
        if (dto.getShipperAddress() != null) order.setShipperAddress(dto.getShipperAddress());
        if (dto.getConsigneeName() != null) order.setConsigneeName(dto.getConsigneeName());
        if (dto.getConsigneePhone() != null) order.setConsigneePhone(dto.getConsigneePhone());
        if (dto.getConsigneeAddress() != null) order.setConsigneeAddress(dto.getConsigneeAddress());
        if (dto.getGoodsDesc() != null) order.setGoodsDesc(dto.getGoodsDesc());
        if (dto.getWeight() != null) order.setWeight(dto.getWeight());
        if (dto.getVolume() != null) order.setVolume(dto.getVolume());
        if (dto.getPieces() != null) order.setPieces(dto.getPieces());
        if (dto.getRemark() != null) order.setRemark(dto.getRemark());
        
        Order updatedOrder = orderRepository.save(order);
        log.info("更新订单成功: {}", updatedOrder.getOrderNo());
        return OrderResponseDTO.fromEntity(updatedOrder);
    }
    
    @Override
    @Transactional
    public OrderResponseDTO auditOrder(Long id, OrderAuditDTO dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在, id: " + id));
        
        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("只有已创建的订单才能审核，当前状态: " + order.getStatus());
        }
        
        if ("PASS".equals(dto.getAction())) {
            order.setStatus("AUDITED");
            log.info("审核通过订单: {}", order.getOrderNo());
        } else if ("REJECT".equals(dto.getAction())) {
            if (dto.getReason() == null || dto.getReason().isBlank()) {
                throw new RuntimeException("驳回原因不能为空");
            }
            order.setStatus("REJECTED");
            order.setRemark(dto.getReason());
            log.info("审核驳回订单: {}, 原因: {}", order.getOrderNo(), dto.getReason());
        } else {
            throw new RuntimeException("无效的审核动作: " + dto.getAction() + ", 仅支持 PASS 或 REJECT");
        }
        
        order = orderRepository.save(order);
        return OrderResponseDTO.fromEntity(order);
    }
    
    @Override
    @Transactional
    public OrderResponseDTO assignOrder(Long id, OrderAssignDTO dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在, id: " + id));
        
        if (!"AUDITED".equals(order.getStatus())) {
            throw new RuntimeException("只有已审核的订单才能分配运力，当前状态: " + order.getStatus());
        }
        
        order.setCarrierId(dto.getCarrierId());
        order.setCarrierName(dto.getCarrierName());
        order.setVehicleNo(dto.getVehicleNo());
        order.setStatus("ASSIGNED");
        
        order = orderRepository.save(order);
        log.info("分配运力成功: orderNo={}, carrier={}, vehicleNo={}", 
                order.getOrderNo(), dto.getCarrierName(), dto.getVehicleNo());
        return OrderResponseDTO.fromEntity(order);
    }
    
    @Override
    @Transactional
    public OrderResponseDTO deliver(Long id, SignConfirmDTO dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在, id: " + id));
        
        if (!"IN_TRANSIT".equals(order.getStatus())) {
            throw new RuntimeException("只有运输中的订单才能签收，当前状态: " + order.getStatus());
        }
        
        order.setStatus("DELIVERED");
        order.setActualDelivery(LocalDateTime.now());
        if (dto.getSignerName() != null) {
            order.setRemark((order.getRemark() != null ? order.getRemark() + "; " : "") 
                    + "签收人: " + dto.getSignerName());
        }
        
        Order savedOrder = orderRepository.save(order);
        log.info("签收确认: orderNo={}, signer={}", savedOrder.getOrderNo(), dto.getSignerName());
        return OrderResponseDTO.fromEntity(savedOrder);
    }
    
    private String generateOrderNo() {
        String datePrefix = "TMS" + LocalDate.now().format(DATE_FORMATTER);
        String searchPrefix = datePrefix + "%";
        Long maxSeq = orderRepository.findMaxSequenceByDatePrefix(searchPrefix);
        long nextSeq = (maxSeq != null ? maxSeq : 0) + 1;
        return datePrefix + String.format("%04d", nextSeq);
    }
}
