package com.tms.service.impl;

import com.tms.entity.OperationLog;
import com.tms.repository.OperationLogRepository;
import com.tms.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {
    
    private final OperationLogRepository operationLogRepository;
    
    @Override
    public void log(Long userId, String username, String action, String targetType, Long targetId, String detail, String ipAddress) {
        OperationLog logEntry = new OperationLog();
        logEntry.setUserId(userId);
        logEntry.setUsername(username);
        logEntry.setAction(action);
        logEntry.setTargetType(targetType);
        logEntry.setTargetId(targetId);
        logEntry.setDetail(detail);
        logEntry.setIpAddress(ipAddress);
        
        operationLogRepository.save(logEntry);
        log.info("记录操作日志: user={}, action={}, target={}", username, action, targetType);
    }
    
    @Override
    public Page<OperationLog> listLogs(Long userId, String action, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return operationLogRepository.findByConditions(userId, action, startTime, endTime, pageable);
    }
}
