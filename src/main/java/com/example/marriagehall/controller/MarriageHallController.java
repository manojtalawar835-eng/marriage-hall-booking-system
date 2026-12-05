package com.example.marriagehall.controller;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.service.MarriageHallService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/hall-bookings")
@CrossOrigin
public class MarriageHallController {
    private final MarriageHallService service;
    public MarriageHallController(MarriageHallService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public HallBookingDTO add(@Valid @RequestBody HallBookingDTO dto) { return service.create(dto); }
    @GetMapping public List<HallBookingDTO> display() { return service.getAll(); }
    @GetMapping("/{id}") public HallBookingDTO get(@PathVariable Integer id) { return service.getById(id); }
    @PutMapping("/{id}") public HallBookingDTO update(@PathVariable Integer id, @Valid @RequestBody HallBookingDTO dto) { return service.update(id, dto); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) { service.delete(id); }
    @GetMapping("/reports/dates")
    public List<HallBookingDTO> dates(@RequestParam LocalDate start, @RequestParam LocalDate end) { return service.byDates(start, end); }
    @GetMapping("/reports/capacity")
    public List<HallBookingDTO> capacity(@RequestParam Integer minCapacity) { return service.byCapacity(minCapacity); }
    @GetMapping("/reports/status")
    public List<HallBookingDTO> status(@RequestParam String status) { return service.byStatus(status); }
    @GetMapping("/halls") public Map<String,Object> halls() { return service.halls(); }
}
