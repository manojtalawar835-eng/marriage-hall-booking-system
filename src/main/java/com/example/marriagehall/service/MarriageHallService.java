package com.example.marriagehall.service;

import com.example.marriagehall.dto.HallBookingDTO;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface MarriageHallService {
    HallBookingDTO create(HallBookingDTO dto);
    List<HallBookingDTO> getAll();
    HallBookingDTO getById(Integer id);
    HallBookingDTO update(Integer id, HallBookingDTO dto);
    void delete(Integer id);
    List<HallBookingDTO> byDates(LocalDate start, LocalDate end);
    List<HallBookingDTO> byCapacity(Integer capacity);
    List<HallBookingDTO> byStatus(String status);
    Map<String, Object> halls();
}
