package com.BusService.service;

import com.BusService.dto.BusDTO;
import java.util.List;

public interface BusService {
    BusDTO createBus(BusDTO busDTO);
    BusDTO getBusById(String busId);
    BusDTO getBusByNumber(String busNumber);
    List<BusDTO> getAllBuses();
    List<BusDTO> getBusesByOperator(String operatorId);
    List<BusDTO> getActiveBuses();
    BusDTO updateBus(String busId, BusDTO busDTO);
    void deleteBus(String busId);
    BusDTO deactivateBus(String busId);
    BusDTO activateBus(String busId);
}