package com.example.demo.service;

import com.example.demo.dto.CreateRideRequest;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.Ride;
import com.example.demo.model.User;
import com.example.demo.repository.RideRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RideService {

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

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
        ride.setCreatedAt(LocalDateTime.now());
        ride.setCreatedDate(LocalDate.now());
        // Set default values for new fields
        ride.setDistanceKm(0.0);
        ride.setFareAmount(0.0);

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

    // API 1: Search rides by pickup OR drop location (OR query + Regex + Case-insensitive)
    public List<Ride> searchRides(String text) {
        Criteria criteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(text, "i"),
                Criteria.where("dropLocation").regex(text, "i")
        );
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 2: Filter rides by distance range (gte/lte comparison)
    public List<Ride> filterByDistance(Double minDistance, Double maxDistance) {
        Criteria criteria = Criteria.where("distanceKm")
                .gte(minDistance)
                .lte(maxDistance);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 3: Filter rides by date range (Date comparison + AND criteria)
    public List<Ride> filterByDateRange(LocalDate startDate, LocalDate endDate) {
        Criteria criteria = Criteria.where("createdDate")
                .gte(startDate)
                .lte(endDate);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 4: Sort rides by fare (ascending or descending)
    public List<Ride> sortRidesByFare(String order) {
        Query query = new Query();
        if ("desc".equalsIgnoreCase(order)) {
            query.with(Sort.by(Sort.Direction.DESC, "fareAmount"));
        } else {
            query.with(Sort.by(Sort.Direction.ASC, "fareAmount"));
        }
        return mongoTemplate.find(query, Ride.class);
    }

    // API 5: Get all rides for a specific user (already exists as getUserRides, but adding for completeness)
    public List<Ride> getRidesByUserId(String userId) {
        return rideRepository.findByUserId(userId);
    }

    // API 6: Get rides for user filtered by status (AND criteria)
    public List<Ride> getRidesByUserIdAndStatus(String userId, String status) {
        Criteria criteria = Criteria.where("userId").is(userId)
                .and("status").is(status);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 7: Get active rides for a driver (Equality + fixed status)
    public List<Ride> getDriverActiveRides(String driverId) {
        Criteria criteria = Criteria.where("driverId").is(driverId)
                .and("status").in("REQUESTED", "ACCEPTED");
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 8: Filter rides by status + keyword search (AND + OR combination)
    public List<Ride> filterByStatusAndKeyword(String status, String keyword) {
        Criteria searchCriteria = new Criteria().orOperator(
                Criteria.where("pickupLocation").regex(keyword, "i"),
                Criteria.where("dropLocation").regex(keyword, "i")
        );

        Criteria criteria = Criteria.where("status").is(status)
                .andOperator(searchCriteria);

        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }

    // API 9: Advanced search with pagination, sorting, and multiple criteria
    public List<Ride> advancedSearch(String keyword, String status, String sortBy,
                                     String order, int page, int size) {
        Criteria criteria = new Criteria();

        // Add keyword search if provided
        if (keyword != null && !keyword.isEmpty()) {
            criteria = criteria.andOperator(
                    new Criteria().orOperator(
                            Criteria.where("pickupLocation").regex(keyword, "i"),
                            Criteria.where("dropLocation").regex(keyword, "i")
                    )
            );
        }

        // Add status filter if provided
        if (status != null && !status.isEmpty()) {
            criteria = criteria.and("status").is(status);
        }

        Query query = new Query(criteria);

        // Add sorting
        if (sortBy != null && !sortBy.isEmpty()) {
            Sort.Direction direction = "desc".equalsIgnoreCase(order) ?
                    Sort.Direction.DESC : Sort.Direction.ASC;
            query.with(Sort.by(direction, sortBy));
        }

        // Add pagination
        Pageable pageable = PageRequest.of(page, size);
        query.with(pageable);

        return mongoTemplate.find(query, Ride.class);
    }

    // API 14: Get rides on a specific date (Date equality)
    public List<Ride> getRidesByDate(LocalDate date) {
        Criteria criteria = Criteria.where("createdDate").is(date);
        Query query = new Query(criteria);
        return mongoTemplate.find(query, Ride.class);
    }
}
