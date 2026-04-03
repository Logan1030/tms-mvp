package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.CarrierSettlement;
import com.tms.dto.SettlementDTO;
import com.tms.service.SettlementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SettlementController {
    
    private final SettlementService settlementService;
    
    @GetMapping("/summary")
    public ApiResponse<SettlementDTO> getSummary() {
        log.info("获取结算汇总");
        SettlementDTO summary = settlementService.getSummary();
        return ApiResponse.success(summary);
    }
    
    @GetMapping("/carrier/{id}")
    public ApiResponse<List<CarrierSettlement>> getCarrierSettlement(@PathVariable Long id) {
        log.info("获取承运商结算: carrierId={}", id);
        List<CarrierSettlement> settlements = settlementService.getCarrierSettlement(id);
        return ApiResponse.success(settlements);
    }
}
