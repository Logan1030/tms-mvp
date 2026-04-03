package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.OrderAuditDTO;
import com.tms.dto.OrderAssignDTO;
import com.tms.dto.OrderCreateDTO;
import com.tms.dto.OrderResponseDTO;
import com.tms.dto.OrderUpdateDTO;
import com.tms.dto.SignConfirmDTO;
import com.tms.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {
    
    private final OrderService orderService;
    
    @GetMapping
    public ApiResponse<Page<OrderResponseDTO>> listOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询订单列表: status={}, page={}, size={}", status, page, size);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        PageRequest pageable = PageRequest.of(page, size, sort);
        Page<OrderResponseDTO> orders = orderService.listOrders(status, pageable);
        return ApiResponse.success(orders);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<OrderResponseDTO> getOrder(@PathVariable Long id) {
        log.info("获取订单详情: id={}", id);
        OrderResponseDTO order = orderService.getOrderById(id);
        return ApiResponse.success(order);
    }
    
    @PostMapping
    public ApiResponse<OrderResponseDTO> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        log.info("创建订单: shipperName={}, consigneeName={}", dto.getShipperName(), dto.getConsigneeName());
        OrderResponseDTO order = orderService.createOrder(dto);
        return ApiResponse.success("订单创建成功", order);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<OrderResponseDTO> updateOrder(
            @PathVariable Long id,
            @RequestBody OrderUpdateDTO dto) {
        log.info("更新订单: id={}", id);
        OrderResponseDTO order = orderService.updateOrder(id, dto);
        return ApiResponse.success("订单更新成功", order);
    }
    
    @PostMapping("/{id}/audit")
    public ApiResponse<OrderResponseDTO> auditOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderAuditDTO dto) {
        log.info("审核订单: id={}, action={}", id, dto.getAction());
        OrderResponseDTO order = orderService.auditOrder(id, dto);
        String message = "PASS".equals(dto.getAction()) ? "审核通过" : "审核驳回";
        return ApiResponse.success(message, order);
    }
    
    @PostMapping("/{id}/assign")
    public ApiResponse<OrderResponseDTO> assignOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderAssignDTO dto) {
        log.info("分配运力: id={}, carrierId={}", id, dto.getCarrierId());
        OrderResponseDTO order = orderService.assignOrder(id, dto);
        return ApiResponse.success("运力分配成功", order);
    }
    
    @PostMapping("/{id}/sign")
    public ApiResponse<OrderResponseDTO> signOrder(
            @PathVariable Long id,
            @RequestBody SignConfirmDTO dto) {
        log.info("签收确认: id={}, signer={}", id, dto.getSignerName());
        OrderResponseDTO order = orderService.deliver(id, dto);
        return ApiResponse.success("签收确认成功", order);
    }
}
