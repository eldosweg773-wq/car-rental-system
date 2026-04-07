package com.example.carrental.service;

import com.example.carrental.dto.RentalRequest;
import com.example.carrental.dto.RentalResponse;
import java.util.List;

public interface RentalService {
    RentalResponse createRental(RentalRequest request);
    List<RentalResponse> getRentalsByUser(Long userId);
}
