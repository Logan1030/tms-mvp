package com.tms.dto;

import com.tms.entity.Carrier;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CarrierResponseDTO {
    private Long id;
    private String name;
    private String contactName;
    private String contactPhone;
    private String address;
    private String licenseNo;
    private String status;
    private String statusText;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CarrierResponseDTO fromEntity(Carrier carrier) {
        CarrierResponseDTO dto = new CarrierResponseDTO();
        dto.setId(carrier.getId());
        dto.setName(carrier.getName());
        dto.setContactName(carrier.getContactName());
        dto.setContactPhone(carrier.getContactPhone());
        dto.setAddress(carrier.getAddress());
        dto.setLicenseNo(carrier.getLicenseNo());
        dto.setStatus(carrier.getStatus());
        dto.setStatusText(getStatusText(carrier.getStatus()));
        dto.setCreatedAt(carrier.getCreatedAt());
        dto.setUpdatedAt(carrier.getUpdatedAt());
        return dto;
    }

    private static String getStatusText(String status) {
        return switch (status) {
            case "ACTIVE" -> "正常";
            case "INACTIVE" -> "停用";
            default -> status;
        };
    }
}
