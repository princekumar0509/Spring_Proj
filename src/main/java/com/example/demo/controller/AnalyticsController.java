package com.example.demo.controller;

import com.example.demo.service.AnalyticsService;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    // API 10: Get rides per day
    @GetMapping("/rides-per-day")
    public ResponseEntity<List<Document>> getRidesPerDay() {
        List<Document> result = analyticsService.getRidesPerDay();
        return ResponseEntity.ok(result);
    }

    // API 11: Get driver summary (total rides, completed, cancelled, avg distance, total fare)
    @GetMapping("/driver/{driverId}/summary")
    public ResponseEntity<Document> getDriverSummary(@PathVariable String driverId) {
        Document result = analyticsService.getDriverSummary(driverId);
        return ResponseEntity.ok(result);
    }

    // API 12: Get user spending (total spent + total completed rides)
    @GetMapping("/user/{userId}/spending")
    public ResponseEntity<Document> getUserSpending(@PathVariable String userId) {
        Document result = analyticsService.getUserSpending(userId);
        return ResponseEntity.ok(result);
    }

    // API 13: Get status summary (count rides grouped by status)
    @GetMapping("/status-summary")
    public ResponseEntity<List<Document>> getStatusSummary() {
        List<Document> result = analyticsService.getStatusSummary();
        return ResponseEntity.ok(result);
    }
}
