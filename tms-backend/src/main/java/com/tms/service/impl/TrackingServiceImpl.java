package com.tms.service.impl;

import com.tms.dto.TrackingCreateDTO;
import com.tms.dto.TrackingResponseDTO;
import com.tms.entity.Tracking;
import com.tms.repository.TrackingRepository;
import com.tms.service.TrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingServiceImpl implements TrackingService {

    private final TrackingRepository trackingRepository;

    @Override
    @Transactional
    public TrackingResponseDTO addTracking(TrackingCreateDTO dto) {
        Tracking tracking = new Tracking();
        tracking.setOrderId(dto.getOrderId());
        tracking.setStatus(dto.getStatus());
        tracking.setLocation(dto.getLocation());
        tracking.setDescription(dto.getDescription());
        tracking.setOperator(dto.getOperator());
        tracking.setOperateTime(dto.getOperateTime());
        
        tracking = trackingRepository.save(tracking);
        log.info("添加轨迹: id={}, orderId={}, status={}", 
                tracking.getId(), tracking.getOrderId(), tracking.getStatus());
        return TrackingResponseDTO.fromEntity(tracking);
    }

    @Override
    public List<TrackingResponseDTO> getTrackingsByOrderId(Long orderId) {
        List<Tracking> trackings = trackingRepository.findByOrderIdOrderByOperateTimeDesc(orderId);
        return trackings.stream()
                .map(TrackingResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
