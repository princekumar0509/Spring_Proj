package com.example.demo.service;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.*;

@Service
public class AnalyticsService {

    @Autowired
    private MongoTemplate mongoTemplate;

    // API 10: Rides per day - Group rides by date and count
    public List<Document> getRidesPerDay() {
        GroupOperation group = group("createdDate")
                .count().as("rideCount");

        ProjectionOperation project = project()
                .and("_id").as("date")
                .and("rideCount").as("count")
                .andExclude("_id");

        SortOperation sort = sort(Sort.Direction.DESC, "date");

        Aggregation aggregation = newAggregation(group, project, sort);

        return mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getMappedResults();
    }

    // API 11: Driver summary - Total rides, completed, cancelled, avg distance, total fare
    public Document getDriverSummary(String driverId) {
        MatchOperation match = match(Criteria.where("driverId").is(driverId));

        GroupOperation group = group()
                .count().as("totalRides")
                .sum(ConditionalOperators.when(Criteria.where("status").is("COMPLETED"))
                        .then(1).otherwise(0)).as("completedRides")
                .sum(ConditionalOperators.when(Criteria.where("status").is("CANCELLED"))
                        .then(1).otherwise(0)).as("cancelledRides")
                .avg("distanceKm").as("avgDistance")
                .sum("fareAmount").as("totalFare");

        ProjectionOperation project = project()
                .and("totalRides").as("totalRides")
                .and("completedRides").as("completedRides")
                .and("cancelledRides").as("cancelledRides")
                .and("avgDistance").as("avgDistance")
                .and("totalFare").as("totalFare");

        Aggregation aggregation = newAggregation(match, group, project);

        return mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getUniqueMappedResult();
    }

    // API 12: User spending - Total spent and total completed rides
    public Document getUserSpending(String userId) {
        MatchOperation match = match(
                new Criteria().andOperator(
                        Criteria.where("userId").is(userId),
                        Criteria.where("status").is("COMPLETED")
                )
        );

        GroupOperation group = group()
                .sum("fareAmount").as("totalSpent")
                .count().as("totalCompletedRides");

        ProjectionOperation project = project()
                .and("totalSpent").as("totalSpent")
                .and("totalCompletedRides").as("totalCompletedRides");

        Aggregation aggregation = newAggregation(match, group, project);

        return mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getUniqueMappedResult();
    }

    // API 13: Status summary - Count rides grouped by status
    public List<Document> getStatusSummary() {
        GroupOperation group = group("status")
                .count().as("count");

        ProjectionOperation project = project()
                .and("_id").as("status")
                .and("count").as("count")
                .andExclude("_id");

        SortOperation sort = sort(Sort.Direction.DESC, "count");

        Aggregation aggregation = newAggregation(group, project, sort);

        return mongoTemplate.aggregate(aggregation, "rides", Document.class)
                .getMappedResults();
    }
}
