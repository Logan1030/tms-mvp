package com.tms.service;

import com.tms.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface OperationLogService {
    void log(Long userId, String username, String action, String targetType, Long targetId, String detail, String ipAddress);
    Page<OperationLog> listLogs(Long userId, String action, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
}
