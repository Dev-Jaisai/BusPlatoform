package com.BusService.service;

import com.BusService.dto.BusOperatorDTO;
import java.util.List;

public interface BusOperatorService {
    BusOperatorDTO createOperator(BusOperatorDTO operatorDTO);
    BusOperatorDTO getOperatorById(String operatorId);
    BusOperatorDTO getOperatorByName(String operatorName);
    List<BusOperatorDTO> getAllOperators();
    List<BusOperatorDTO> getApprovedOperators();
    List<BusOperatorDTO> getActiveOperators();
    List<BusOperatorDTO> getPendingApprovalOperators();
    BusOperatorDTO updateOperator(String operatorId, BusOperatorDTO operatorDTO);
    void deleteOperator(String operatorId);
    BusOperatorDTO approveOperator(String operatorId);
    BusOperatorDTO rejectOperator(String operatorId);
    BusOperatorDTO deactivateOperator(String operatorId);
    BusOperatorDTO activateOperator(String operatorId);
}