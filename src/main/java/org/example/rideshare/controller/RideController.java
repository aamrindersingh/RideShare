package org.example.rideshare.controller;

import jakarta.validation.Valid;
import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.service.RideService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // USER creates a ride
    @PostMapping("/rides")
    public ResponseEntity<RideResponse> createRide(@Valid @RequestBody CreateRideRequest request,
                                                   Authentication auth) {
        String username = auth.getName();
        RideResponse response = rideService.createRide(request, username);
        return ResponseEntity.ok(response);
    }

    // USER gets their rides
    @GetMapping("/user/rides")
    public ResponseEntity<List<RideResponse>> getMyRides(Authentication auth) {
        String username = auth.getName();
        List<RideResponse> rides = rideService.getUserRides(username);
        return ResponseEntity.ok(rides);
    }

    // DRIVER gets pending ride requests
    @GetMapping("/driver/rides/requests")
    public ResponseEntity<List<RideResponse>> getPendingRides() {
        List<RideResponse> rides = rideService.getPendingRides();
        return ResponseEntity.ok(rides);
    }

    // DRIVER accepts a ride
    @PostMapping("/driver/rides/{rideId}/accept")
    public ResponseEntity<RideResponse> acceptRide(@PathVariable String rideId,
                                                   Authentication auth) {
        String driverUsername = auth.getName();
        RideResponse response = rideService.acceptRide(rideId, driverUsername);
        return ResponseEntity.ok(response);
    }

    // USER or DRIVER completes a ride
    @PostMapping("/rides/{rideId}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable String rideId,
                                                     Authentication auth) {
        String username = auth.getName();
        RideResponse response = rideService.completeRide(rideId, username);
        return ResponseEntity.ok(response);
    }
}


