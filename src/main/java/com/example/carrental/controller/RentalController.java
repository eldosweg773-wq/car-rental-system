package com.example.carrental.controller;

import com.example.carrental.dto.ApiResponse;
import com.example.carrental.dto.RentalRequest;
import com.example.carrental.dto.RentalResponse;
import com.example.carrental.service.RentalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class RentalController {

    private final RentalService rentalService;

    @PostMapping
    public ResponseEntity<ApiResponse<RentalResponse>> createRental(@Valid @RequestBody RentalRequest request, Authentication authentication) {
        // Get userId from authentication
        Long userId = 1L; // TODO: get from SecurityContext
        RentalResponse rental = rentalService.createRental(request);
        return ResponseEntity.ok(ApiResponse.success("Rental created", rental));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RentalResponse>>> getMyRentals(Authentication authentication) {
        Long userId = 1L; // TODO: get from SecurityContext
        List<RentalResponse> rentals = rentalService.getRentalsByUser(userId);
        return ResponseEntity.ok(ApiResponse.success("Rentals fetched", rentals));
    }
}
