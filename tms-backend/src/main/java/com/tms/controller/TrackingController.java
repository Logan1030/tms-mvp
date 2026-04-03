package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.TrackingCreateDTO;
import com.tms.dto.TrackingResponseDTO;
import com.tms.service.TrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TrackingController {

    private final TrackingService trackingService;

    @PostMapping
    public ApiResponse<TrackingResponseDTO> addTracking(@Valid @RequestBody TrackingCreateDTO dto) {
        log.info("添加轨迹: orderId={}, status={}", dto.getOrderId(), dto.getStatus());
        TrackingResponseDTO tracking = trackingService.addTracking(dto);
        return ApiResponse.success("轨迹添加成功", tracking);
    }

    @GetMapping("/order/{orderId}")
    public ApiResponse<List<TrackingResponseDTO>> getTrackingsByOrder(@PathVariable Long orderId) {
        log.info("获取订单轨迹: orderId={}", orderId);
        List<TrackingResponseDTO> trackings = trackingService.getTrackingsByOrderId(orderId);
        return ApiResponse.success(trackings);
    }
}
