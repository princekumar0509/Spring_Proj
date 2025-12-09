package com.example.demo.controller;

import com.example.demo.dto.CreateRideRequest;
import com.example.demo.model.Ride;
import com.example.demo.service.RideService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    @Autowired
    private RideService rideService;

    // Create a ride (USER)
    @PostMapping("/rides")
    public ResponseEntity<Ride> createRide(@Valid @RequestBody CreateRideRequest request) {
        Ride ride = rideService.createRide(request);
        return ResponseEntity.ok(ride);
    }

    // Get user's own rides (USER)
    @GetMapping("/user/rides")
    public ResponseEntity<List<Ride>> getUserRides() {
        List<Ride> rides = rideService.getUserRides();
        return ResponseEntity.ok(rides);
    }

    // Complete a ride (USER or DRIVER)
    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<Ride> completeRide(@PathVariable String rideId) {
        Ride ride = rideService.completeRide(rideId);
        return ResponseEntity.ok(ride);
    }

    // API 1: Search rides by keyword (OR query + Regex)
    @GetMapping("/rides/search")
    public ResponseEntity<List<Ride>> searchRides(@RequestParam String text) {
        List<Ride> rides = rideService.searchRides(text);
        return ResponseEntity.ok(rides);
    }

    // API 2: Filter rides by distance range
    @GetMapping("/rides/filter-distance")
    public ResponseEntity<List<Ride>> filterByDistance(
            @RequestParam Double min,
            @RequestParam Double max) {
        List<Ride> rides = rideService.filterByDistance(min, max);
        return ResponseEntity.ok(rides);
    }

    // API 3: Filter rides by date range
    @GetMapping("/rides/filter-date-range")
    public ResponseEntity<List<Ride>> filterByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<Ride> rides = rideService.filterByDateRange(start, end);
        return ResponseEntity.ok(rides);
    }

    // API 4: Sort rides by fare
    @GetMapping("/rides/sort")
    public ResponseEntity<List<Ride>> sortRidesByFare(@RequestParam String order) {
        List<Ride> rides = rideService.sortRidesByFare(order);
        return ResponseEntity.ok(rides);
    }

    // API 5: Get rides for a specific user
    @GetMapping("/rides/user/{userId}")
    public ResponseEntity<List<Ride>> getRidesByUserId(@PathVariable String userId) {
        List<Ride> rides = rideService.getRidesByUserId(userId);
        return ResponseEntity.ok(rides);
    }

    // API 6: Get rides for user by status
    @GetMapping("/rides/user/{userId}/status/{status}")
    public ResponseEntity<List<Ride>> getRidesByUserIdAndStatus(
            @PathVariable String userId,
            @PathVariable String status) {
        List<Ride> rides = rideService.getRidesByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(rides);
    }

    // API 7: Get driver's active rides
    @GetMapping("/driver/{driverId}/active-rides")
    public ResponseEntity<List<Ride>> getDriverActiveRides(@PathVariable String driverId) {
        List<Ride> rides = rideService.getDriverActiveRides(driverId);
        return ResponseEntity.ok(rides);
    }

    // API 8: Filter rides by status and keyword
    @GetMapping("/rides/filter-status")
    public ResponseEntity<List<Ride>> filterByStatusAndKeyword(
            @RequestParam String status,
            @RequestParam String search) {
        List<Ride> rides = rideService.filterByStatusAndKeyword(status, search);
        return ResponseEntity.ok(rides);
    }

    // API 9: Advanced search with pagination and sorting
    @GetMapping("/rides/advanced-search")
    public ResponseEntity<List<Ride>> advancedSearch(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "createdAt") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Ride> rides = rideService.advancedSearch(search, status, sort, order, page, size);
        return ResponseEntity.ok(rides);
    }

    // API 14: Get rides by specific date
    @GetMapping("/rides/date/{date}")
    public ResponseEntity<List<Ride>> getRidesByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Ride> rides = rideService.getRidesByDate(date);
        return ResponseEntity.ok(rides);
    }
}
