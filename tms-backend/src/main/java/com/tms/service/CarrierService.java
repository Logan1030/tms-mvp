package com.tms.service;

import com.tms.dto.CarrierCreateDTO;
import com.tms.dto.CarrierResponseDTO;
import com.tms.dto.CarrierUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CarrierService {
    
    Page<CarrierResponseDTO> listCarriers(String status, Pageable pageable);
    
    CarrierResponseDTO getCarrierById(Long id);
    
    CarrierResponseDTO createCarrier(CarrierCreateDTO dto);
    
    CarrierResponseDTO updateCarrier(Long id, CarrierUpdateDTO dto);
    
    void deleteCarrier(Long id);
}
