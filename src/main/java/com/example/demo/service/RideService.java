package com.example.demo.service;

import com.example.demo.dto.CreateRideRequest;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Ride;
import com.example.demo.model.User;
import com.example.demo.repository.RideRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserRepository userRepository;

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private User getCurrentUser() {
        String username = getCurrentUsername();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    // Create a ride request (USER)
    public Ride createRide(CreateRideRequest request) {
        User user = getCurrentUser();

        if (!user.getRole().equals("ROLE_USER")) {
            throw new BadRequestException("Only users with ROLE_USER can request rides");
        }

        Ride ride = new Ride();
        ride.setUserId(user.getId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());

        return rideRepository.save(ride);
    }

    // Get all pending ride requests (DRIVER)
    public List<Ride> getPendingRides() {
        return rideRepository.findByStatus("REQUESTED");
    }

    // Accept a ride (DRIVER)
    public Ride acceptRide(String rideId) {
        User driver = getCurrentUser();

        if (!driver.getRole().equals("ROLE_DRIVER")) {
            throw new BadRequestException("Only users with ROLE_DRIVER can accept rides");
        }

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("REQUESTED")) {
            throw new BadRequestException("Ride is not in REQUESTED status");
        }

        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");

        return rideRepository.save(ride);
    }

    // Complete a ride (DRIVER or USER)
    public Ride completeRide(String rideId) {
        User currentUser = getCurrentUser();

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("ACCEPTED")) {
            throw new BadRequestException("Ride must be ACCEPTED before it can be completed");
        }

        // Check if user is either the passenger or the driver
        if (!ride.getUserId().equals(currentUser.getId()) &&
            !currentUser.getId().equals(ride.getDriverId())) {
            throw new BadRequestException("You are not authorized to complete this ride");
        }

        ride.setStatus("COMPLETED");

        return rideRepository.save(ride);
    }

    // Get user's own rides (USER)
    public List<Ride> getUserRides() {
        User user = getCurrentUser();
        return rideRepository.findByUserId(user.getId());
    }

    // Get ride by ID
    public Ride getRideById(String rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
    }
}
