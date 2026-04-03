package com.tms.service.impl;

import com.tms.dto.CarrierCreateDTO;
import com.tms.dto.CarrierResponseDTO;
import com.tms.dto.CarrierUpdateDTO;
import com.tms.entity.Carrier;
import com.tms.repository.CarrierRepository;
import com.tms.service.CarrierService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CarrierServiceImpl implements CarrierService {

    private final CarrierRepository carrierRepository;

    @Override
    public Page<CarrierResponseDTO> listCarriers(String status, Pageable pageable) {
        Page<Carrier> page;
        if (status != null && !status.isBlank()) {
            page = carrierRepository.findByStatus(status, pageable);
        } else {
            page = carrierRepository.findAll(pageable);
        }
        return page.map(CarrierResponseDTO::fromEntity);
    }

    @Override
    public CarrierResponseDTO getCarrierById(Long id) {
        Carrier carrier = carrierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("承运商不存在: id=" + id));
        return CarrierResponseDTO.fromEntity(carrier);
    }

    @Override
    @Transactional
    public CarrierResponseDTO createCarrier(CarrierCreateDTO dto) {
        Carrier carrier = new Carrier();
        carrier.setName(dto.getName());
        carrier.setContactName(dto.getContactName());
        carrier.setContactPhone(dto.getContactPhone());
        carrier.setAddress(dto.getAddress());
        carrier.setLicenseNo(dto.getLicenseNo());
        carrier.setStatus(dto.getStatus() != null ? dto.getStatus() : "ACTIVE");
        
        carrier = carrierRepository.save(carrier);
        log.info("创建承运商: id={}, name={}", carrier.getId(), carrier.getName());
        return CarrierResponseDTO.fromEntity(carrier);
    }

    @Override
    @Transactional
    public CarrierResponseDTO updateCarrier(Long id, CarrierUpdateDTO dto) {
        Carrier carrier = carrierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("承运商不存在: id=" + id));
        
        if (dto.getName() != null) {
            carrier.setName(dto.getName());
        }
        if (dto.getContactName() != null) {
            carrier.setContactName(dto.getContactName());
        }
        if (dto.getContactPhone() != null) {
            carrier.setContactPhone(dto.getContactPhone());
        }
        if (dto.getAddress() != null) {
            carrier.setAddress(dto.getAddress());
        }
        if (dto.getLicenseNo() != null) {
            carrier.setLicenseNo(dto.getLicenseNo());
        }
        if (dto.getStatus() != null) {
            carrier.setStatus(dto.getStatus());
        }
        
        carrier = carrierRepository.save(carrier);
        log.info("更新承运商: id={}", id);
        return CarrierResponseDTO.fromEntity(carrier);
    }

    @Override
    @Transactional
    public void deleteCarrier(Long id) {
        if (!carrierRepository.existsById(id)) {
            throw new RuntimeException("承运商不存在: id=" + id);
        }
        carrierRepository.deleteById(id);
        log.info("删除承运商: id={}", id);
    }
}
