package com.example.marriagehall.service;

import com.example.marriagehall.dto.HallBookingDTO;
import com.example.marriagehall.model.MarriageHallBooking;
import com.example.marriagehall.repository.MarriageHallRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional
public class MarriageHallServiceImpl implements MarriageHallService {
    private final MarriageHallRepository repository;
    private final Map<String, HallInfo> hallCatalog = new LinkedHashMap<>();

    public MarriageHallServiceImpl(MarriageHallRepository repository) {
        this.repository = repository;
        hallCatalog.put("Royal Palace Convention Hall", new HallInfo(500, new BigDecimal("85000.00")));
        hallCatalog.put("Grand Lotus Wedding Hall", new HallInfo(350, new BigDecimal("65000.00")));
        hallCatalog.put("Maharaja Banquet Hall", new HallInfo(250, new BigDecimal("50000.00")));
        hallCatalog.put("Green Garden Function Hall", new HallInfo(180, new BigDecimal("35000.00")));
        hallCatalog.put("Sree Lakshmi Kalyana Mantapa", new HallInfo(120, new BigDecimal("25000.00")));
    }

    @Override public HallBookingDTO create(HallBookingDTO dto) {
        validateAndSetHallDetails(dto, null);
        MarriageHallBooking entity = new MarriageHallBooking();
        copy(dto, entity);
        return toDto(repository.save(entity));
    }
    @Override @Transactional(readOnly=true) public List<HallBookingDTO> getAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }
    @Override @Transactional(readOnly=true) public HallBookingDTO getById(Integer id) {
        return toDto(find(id));
    }
    @Override public HallBookingDTO update(Integer id, HallBookingDTO dto) {
        MarriageHallBooking entity = find(id);
        validateAndSetHallDetails(dto, id);
        copy(dto, entity);
        return toDto(repository.save(entity));
    }
    @Override public void delete(Integer id) { repository.delete(find(id)); }
    @Override @Transactional(readOnly=true) public List<HallBookingDTO> byDates(LocalDate start, LocalDate end) {
        if (start == null || end == null || end.isBefore(start)) throw new IllegalArgumentException("Please provide a valid start and end date.");
        return repository.findByEventDateBetween(start, end).stream().map(this::toDto).toList();
    }
    @Override @Transactional(readOnly=true) public List<HallBookingDTO> byCapacity(Integer capacity) {
        if (capacity == null || capacity <= 50) throw new IllegalArgumentException("Minimum capacity must be greater than 50.");
        return repository.findByHallCapacityGreaterThanEqual(capacity).stream().map(this::toDto).toList();
    }
    @Override @Transactional(readOnly=true) public List<HallBookingDTO> byStatus(String status) {
        return repository.findByBookingStatusIgnoreCase(status).stream().map(this::toDto).toList();
    }
    @Override @Transactional(readOnly=true) public Map<String, Object> halls() {
        Map<String,Object> result = new LinkedHashMap<>();
        hallCatalog.forEach((name, info) -> result.put(name, Map.of("capacity", info.capacity, "rentAmount", info.rent)));
        return result;
    }
    private void validateAndSetHallDetails(HallBookingDTO dto, Integer currentId) {
        if (dto.getEventDate() == null || !dto.getEventDate().isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Event date must be in the future.");
        HallInfo info = hallCatalog.get(dto.getHallName());
        if (info == null) throw new IllegalArgumentException("Please select a hall from the available hall list.");
        if (info.capacity <= 50) throw new IllegalArgumentException("Hall capacity must be greater than 50.");
        if (dto.getCustomerName() == null || !dto.getCustomerName().trim().matches("[A-Za-z]+(?: [A-Za-z]+)*"))
            throw new IllegalArgumentException("Customer name must contain English letters only, with single spaces between names.");
        if (dto.getHallCapacity() == null || dto.getHallCapacity() <= 50)
            throw new IllegalArgumentException("Hall capacity must be greater than 50.");
        if (dto.getRentAmount() == null || dto.getRentAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Rent amount must be greater than zero.");
        boolean conflict = currentId == null
            ? repository.existsByHallNameIgnoreCaseAndEventDateAndBookingStatusNotIgnoreCase(dto.getHallName(), dto.getEventDate(), "CANCELLED")
            : repository.existsByHallNameIgnoreCaseAndEventDateAndBookingStatusNotIgnoreCaseAndBookingIdNot(dto.getHallName(), dto.getEventDate(), "CANCELLED", currentId);
        if (conflict) throw new IllegalArgumentException("This hall is already booked for the selected date. Please choose another date or hall.");
        // Keep the capacity and rent entered by the user; hall selection only supplies defaults in the UI.
        if (dto.getBookingStatus() == null || !List.of("CONFIRMED","PENDING","CANCELLED").contains(dto.getBookingStatus().toUpperCase(Locale.ROOT)))
            throw new IllegalArgumentException("Choose CONFIRMED, PENDING or CANCELLED status.");
        dto.setBookingStatus(dto.getBookingStatus().toUpperCase(Locale.ROOT));
    }
    private MarriageHallBooking find(Integer id) {
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Booking " + id + " was not found."));
    }
    private void copy(HallBookingDTO d, MarriageHallBooking e) {
        e.setCustomerName(d.getCustomerName().trim()); e.setHallName(d.getHallName());
        e.setEventDate(d.getEventDate()); e.setHallCapacity(d.getHallCapacity());
        e.setRentAmount(d.getRentAmount()); e.setBookingStatus(d.getBookingStatus());
    }
    private HallBookingDTO toDto(MarriageHallBooking e) {
        HallBookingDTO d = new HallBookingDTO(); d.setBookingId(e.getBookingId());
        d.setCustomerName(e.getCustomerName()); d.setHallName(e.getHallName()); d.setEventDate(e.getEventDate());
        d.setHallCapacity(e.getHallCapacity()); d.setRentAmount(e.getRentAmount()); d.setBookingStatus(e.getBookingStatus()); return d;
    }
    private record HallInfo(int capacity, BigDecimal rent) {}
}
