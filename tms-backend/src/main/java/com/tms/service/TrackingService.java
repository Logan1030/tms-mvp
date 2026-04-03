package com.tms.service;

import com.tms.dto.TrackingCreateDTO;
import com.tms.dto.TrackingResponseDTO;

import java.util.List;

public interface TrackingService {
    
    TrackingResponseDTO addTracking(TrackingCreateDTO dto);
    
    List<TrackingResponseDTO> getTrackingsByOrderId(Long orderId);
}
