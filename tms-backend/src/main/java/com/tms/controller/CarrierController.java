package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.CarrierCreateDTO;
import com.tms.dto.CarrierResponseDTO;
import com.tms.dto.CarrierUpdateDTO;
import com.tms.service.CarrierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/carriers")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CarrierController {

    private final CarrierService carrierService;

    @GetMapping
    public ApiResponse<Page<CarrierResponseDTO>> listCarriers(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询承运商列表: status={}, page={}, size={}", status, page, size);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        PageRequest pageable = PageRequest.of(page, size, sort);
        Page<CarrierResponseDTO> carriers = carrierService.listCarriers(status, pageable);
        return ApiResponse.success(carriers);
    }

    @GetMapping("/{id}")
    public ApiResponse<CarrierResponseDTO> getCarrier(@PathVariable Long id) {
        log.info("获取承运商详情: id={}", id);
        CarrierResponseDTO carrier = carrierService.getCarrierById(id);
        return ApiResponse.success(carrier);
    }

    @PostMapping
    public ApiResponse<CarrierResponseDTO> createCarrier(@Valid @RequestBody CarrierCreateDTO dto) {
        log.info("创建承运商: name={}", dto.getName());
        CarrierResponseDTO carrier = carrierService.createCarrier(dto);
        return ApiResponse.success("承运商创建成功", carrier);
    }

    @PutMapping("/{id}")
    public ApiResponse<CarrierResponseDTO> updateCarrier(
            @PathVariable Long id,
            @RequestBody CarrierUpdateDTO dto) {
        log.info("更新承运商: id={}", id);
        CarrierResponseDTO carrier = carrierService.updateCarrier(id, dto);
        return ApiResponse.success("承运商更新成功", carrier);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCarrier(@PathVariable Long id) {
        log.info("删除承运商: id={}", id);
        carrierService.deleteCarrier(id);
        return ApiResponse.success("承运商删除成功", null);
    }
}
