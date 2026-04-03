package com.tms.service.impl;

import com.tms.dto.CarrierSettlement;
import com.tms.dto.SettlementDTO;
import com.tms.entity.Order;
import com.tms.repository.OrderRepository;
import com.tms.service.SettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {
    
    private final OrderRepository orderRepository;
    
    @Override
    public SettlementDTO getSummary() {
        List<Order> allOrders = orderRepository.findAll();
        
        Long totalOrders = (long) allOrders.size();
        BigDecimal totalFreight = BigDecimal.ZERO;
        Map<Long, CarrierSettlement> carrierMap = new HashMap<>();
        
        for (Order order : allOrders) {
            BigDecimal freight = extractFreight(order);
            totalFreight = totalFreight.add(freight);
            
            if (order.getCarrierId() != null) {
                CarrierSettlement cs = carrierMap.computeIfAbsent(order.getCarrierId(), 
                        k -> new CarrierSettlement(order.getCarrierId(), order.getCarrierName(), 0L, BigDecimal.ZERO));
                cs.setOrderCount(cs.getOrderCount() + 1);
                cs.setTotalFreight(cs.getTotalFreight().add(freight));
            }
        }
        
        BigDecimal avgFreight = totalOrders > 0 
                ? totalFreight.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO;
        
        log.info("结算汇总: 总订单={}, 总运费={}", totalOrders, totalFreight);
        
        return new SettlementDTO(totalOrders, totalFreight, avgFreight, new ArrayList<>(carrierMap.values()));
    }
    
    @Override
    public List<CarrierSettlement> getCarrierSettlement(Long carrierId) {
        List<Order> orders = orderRepository.findAll().stream()
                .filter(o -> carrierId.equals(o.getCarrierId()))
                .toList();
        
        Long orderCount = (long) orders.size();
        BigDecimal totalFreight = orders.stream()
                .map(this::extractFreight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        String carrierName = orders.isEmpty() ? "未知" : orders.get(0).getCarrierName();
        
        log.info("承运商结算: carrierId={}, 订单数={}, 运费={}", carrierId, orderCount, totalFreight);
        
        return List.of(new CarrierSettlement(carrierId, carrierName, orderCount, totalFreight));
    }
    
    private BigDecimal extractFreight(Order order) {
        try {
            if (order.getRemark() != null && order.getRemark().contains("运费:")) {
                int idx = order.getRemark().indexOf("运费:");
                String num = order.getRemark().substring(idx + 3).replaceAll("[^0-9.]", "");
                return num.isEmpty() ? BigDecimal.ZERO : new BigDecimal(num);
            }
        } catch (Exception e) {
            // ignore
        }
        return BigDecimal.ZERO;
    }
}
