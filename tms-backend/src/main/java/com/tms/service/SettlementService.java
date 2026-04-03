package com.tms.service;

import com.tms.dto.CarrierSettlement;
import com.tms.dto.SettlementDTO;
import java.util.List;

public interface SettlementService {
    SettlementDTO getSummary();
    List<CarrierSettlement> getCarrierSettlement(Long carrierId);
}
