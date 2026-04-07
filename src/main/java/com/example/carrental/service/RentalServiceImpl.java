package com.example.carrental.service;

import com.example.carrental.dto.RentalRequest;
import com.example.carrental.dto.RentalResponse;
import com.example.carrental.entity.Car;
import com.example.carrental.entity.Rental;
import com.example.carrental.entity.User;
import com.example.carrental.repository.CarRepository;
import com.example.carrental.repository.RentalRepository;
import com.example.carrental.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RentalServiceImpl implements RentalService {

    private final RentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public RentalServiceImpl(RentalRepository rentalRepository, CarRepository carRepository, UserRepository userRepository) {
        this.rentalRepository = rentalRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    @Override
    public RentalResponse createRental(RentalRequest request) {
        Car car = carRepository.findById(request.getCarId())
            .orElseThrow(() -> new RuntimeException("Car not found"));

        // Check availability (simple check, no overlapping rentals)
        LocalDate start = request.getStartDate();
        LocalDate end = request.getEndDate();
        if (start.isAfter(end)) {
            throw new RuntimeException("Invalid dates");
        }

        long days = ChronoUnit.DAYS.between(start, end);
        BigDecimal totalPrice = BigDecimal.valueOf(days).multiply(BigDecimal.valueOf(car.getPricePerDay()));

        Rental rental = new Rental();
        rental.setCar(car);
        rental.setUser(null); // TODO: set from authentication
        rental.setStartDate(start);
        rental.setEndDate(end);
        rental.setTotalPrice(totalPrice);

        Rental savedRental = rentalRepository.save(rental);

        return mapToResponse(savedRental);
    }

    @Override
    public List<RentalResponse> getRentalsByUser(Long userId) {
        return rentalRepository.findByUserId(userId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }

    private RentalResponse mapToResponse(Rental rental) {
        RentalResponse response = new RentalResponse();
        response.setId(rental.getId());
        response.setUserId(rental.getUser().getId());
        response.setCarId(rental.getCar().getId());
        response.setStartDate(rental.getStartDate());
        response.setEndDate(rental.getEndDate());
        response.setTotalPrice(rental.getTotalPrice());
        return response;
    }
}
