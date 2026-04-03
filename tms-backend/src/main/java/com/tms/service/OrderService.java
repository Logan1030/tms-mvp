package com.tms.service;

import com.tms.dto.OrderAuditDTO;
import com.tms.dto.OrderAssignDTO;
import com.tms.dto.OrderCreateDTO;
import com.tms.dto.OrderResponseDTO;
import com.tms.dto.OrderUpdateDTO;
import com.tms.dto.SignConfirmDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    
    Page<OrderResponseDTO> listOrders(String status, Pageable pageable);
    
    OrderResponseDTO getOrderById(Long id);
    
    OrderResponseDTO createOrder(OrderCreateDTO dto);
    
    OrderResponseDTO updateOrder(Long id, OrderUpdateDTO dto);
    
    OrderResponseDTO auditOrder(Long id, OrderAuditDTO dto);
    
    OrderResponseDTO assignOrder(Long id, OrderAssignDTO dto);
    
    OrderResponseDTO deliver(Long id, SignConfirmDTO dto);
}
