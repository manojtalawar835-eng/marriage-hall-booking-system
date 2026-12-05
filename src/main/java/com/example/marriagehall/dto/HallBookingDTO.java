package com.example.marriagehall.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class HallBookingDTO {
    private Integer bookingId;
    @NotBlank @Size(max=100)
    private String customerName;
    @NotBlank @Size(max=100)
    private String hallName;
    @NotNull
    @Future(message="Event date must be in the future")
    private LocalDate eventDate;
    @NotNull @Min(value=51, message="Hall capacity must be greater than 50")
    private Integer hallCapacity;
    @NotNull @DecimalMin(value="0.01", message="Rent must be greater than zero")
    private BigDecimal rentAmount;
    @NotBlank @Pattern(regexp="(?i)CONFIRMED|PENDING|CANCELLED", message="Status must be CONFIRMED, PENDING or CANCELLED")
    private String bookingStatus;

    public Integer getBookingId(){return bookingId;} public void setBookingId(Integer v){bookingId=v;}
    public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;}
    public String getHallName(){return hallName;} public void setHallName(String v){hallName=v;}
    public LocalDate getEventDate(){return eventDate;} public void setEventDate(LocalDate v){eventDate=v;}
    public Integer getHallCapacity(){return hallCapacity;} public void setHallCapacity(Integer v){hallCapacity=v;}
    public BigDecimal getRentAmount(){return rentAmount;} public void setRentAmount(BigDecimal v){rentAmount=v;}
    public String getBookingStatus(){return bookingStatus;} public void setBookingStatus(String v){bookingStatus=v;}
}
