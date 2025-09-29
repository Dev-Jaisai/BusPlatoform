package com.BusService.service;

import com.BusService.dto.BusRouteAssignmentDTO;
import java.util.List;

public interface BusRouteAssignmentService {
    BusRouteAssignmentDTO createAssignment(BusRouteAssignmentDTO assignmentDTO);
    BusRouteAssignmentDTO getAssignmentById(String assignmentId);
    List<BusRouteAssignmentDTO> getAssignmentsByBus(String busId);
    List<BusRouteAssignmentDTO> getAssignmentsByRoute(String originCity, String destinationCity);
    List<BusRouteAssignmentDTO> getActiveAssignments();
    List<BusRouteAssignmentDTO> getAllAssignments();
    BusRouteAssignmentDTO updateAssignment(String assignmentId, BusRouteAssignmentDTO assignmentDTO);
    void deleteAssignment(String assignmentId);
    BusRouteAssignmentDTO deactivateAssignment(String assignmentId);
    BusRouteAssignmentDTO activateAssignment(String assignmentId);
    boolean isBusAssignedToRoute(String busId, String originCity, String destinationCity);
}