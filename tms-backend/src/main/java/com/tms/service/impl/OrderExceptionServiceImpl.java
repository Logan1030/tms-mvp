package com.tms.service.impl;

import com.tms.dto.ExceptionCreateDTO;
import com.tms.dto.ExceptionResponseDTO;
import com.tms.entity.OrderException;
import com.tms.repository.OrderExceptionRepository;
import com.tms.service.OrderExceptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderExceptionServiceImpl implements OrderExceptionService {
    
    private final OrderExceptionRepository repository;
    
    @Override
    @Transactional
    public ExceptionResponseDTO createException(ExceptionCreateDTO dto) {
        OrderException exception = new OrderException();
        exception.setOrderId(dto.getOrderId());
        exception.setExceptionType(dto.getExceptionType());
        exception.setDescription(dto.getDescription());
        exception.setStatus("PENDING");
        
        OrderException saved = repository.save(exception);
        log.info("创建异常记录: orderId={}, type={}", dto.getOrderId(), dto.getExceptionType());
        return ExceptionResponseDTO.fromEntity(saved);
    }
    
    @Override
    public List<ExceptionResponseDTO> getExceptionsByOrderId(Long orderId) {
        return repository.findByOrderId(orderId).stream()
                .map(ExceptionResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
    
    @Override
    public ExceptionResponseDTO getExceptionById(Long id) {
        OrderException exception = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("异常记录不存在, id: " + id));
        return ExceptionResponseDTO.fromEntity(exception);
    }
    
    @Override
    @Transactional
    public ExceptionResponseDTO resolveException(Long id, String handleResult, String handler) {
        OrderException exception = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("异常记录不存在, id: " + id));
        
        exception.setStatus("RESOLVED");
        exception.setHandleResult(handleResult);
        exception.setHandler(handler);
        exception.setHandleTime(LocalDateTime.now());
        
        OrderException saved = repository.save(exception);
        log.info("处理异常: id={}, handler={}", id, handler);
        return ExceptionResponseDTO.fromEntity(saved);
    }
}
