package com.example.carrental.dto;

import lombok.Data;

@Data
public class CarResponse {
    private Long id;
    private String brand;
    private String model;
    private Integer year;
    private String vin;
    private Double pricePerDay;
}
