package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.ExceptionCreateDTO;
import com.tms.dto.ExceptionResponseDTO;
import com.tms.service.OrderExceptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/exceptions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderExceptionController {
    
    private final OrderExceptionService exceptionService;
    
    @PostMapping
    public ApiResponse<ExceptionResponseDTO> createException(@Valid @RequestBody ExceptionCreateDTO dto) {
        log.info("登记异常: orderId={}, type={}", dto.getOrderId(), dto.getExceptionType());
        ExceptionResponseDTO result = exceptionService.createException(dto);
        return ApiResponse.success("异常登记成功", result);
    }
    
    @GetMapping
    public ApiResponse<List<ExceptionResponseDTO>> getExceptions(@RequestParam(required = false) Long orderId) {
        if (orderId != null) {
            List<ExceptionResponseDTO> exceptions = exceptionService.getExceptionsByOrderId(orderId);
            return ApiResponse.success(exceptions);
        }
        return ApiResponse.success(List.of());
    }
    
    @GetMapping("/{id}")
    public ApiResponse<ExceptionResponseDTO> getException(@PathVariable Long id) {
        ExceptionResponseDTO exception = exceptionService.getExceptionById(id);
        return ApiResponse.success(exception);
    }
    
    @PutMapping("/{id}/resolve")
    public ApiResponse<ExceptionResponseDTO> resolveException(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String handleResult = body.get("handleResult");
        String handler = body.get("handler");
        log.info("处理异常: id={}, handler={}", id, handler);
        ExceptionResponseDTO result = exceptionService.resolveException(id, handleResult, handler);
        return ApiResponse.success("异常处理完成", result);
    }
}
