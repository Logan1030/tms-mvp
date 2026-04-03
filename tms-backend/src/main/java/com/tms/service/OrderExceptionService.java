package com.tms.service;

import com.tms.dto.ExceptionCreateDTO;
import com.tms.dto.ExceptionResponseDTO;
import java.util.List;

public interface OrderExceptionService {
    ExceptionResponseDTO createException(ExceptionCreateDTO dto);
    List<ExceptionResponseDTO> getExceptionsByOrderId(Long orderId);
    ExceptionResponseDTO getExceptionById(Long id);
    ExceptionResponseDTO resolveException(Long id, String handleResult, String handler);
}
