package com.example.carrental.service;

import com.example.carrental.dto.CarRequest;
import com.example.carrental.dto.CarResponse;
import java.util.List;

public interface CarService {
    CarResponse createCar(CarRequest request);
    CarResponse getCarById(Long id);
    List<CarResponse> getAllCars();
    CarResponse updateCar(Long id, CarRequest request);
    void deleteCar(Long id);
}
