package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.RideRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final AuthService authService;

    public RideService(RideRepository rideRepository, AuthService authService) {
        this.rideRepository = rideRepository;
        this.authService = authService;
    }

    public RideResponse createRide(CreateRideRequest request, String username) {
        User user = authService.getUserByUsername(username);

        Ride ride = new Ride(
                user.getId(),
                request.getPickupLocation(),
                request.getDropLocation()
        );

        Ride saved = rideRepository.save(ride);
        return RideResponse.fromRide(saved);
    }

    public List<RideResponse> getUserRides(String username) {
        User user = authService.getUserByUsername(username);
        List<Ride> rides = rideRepository.findByUserId(user.getId());
        return rides.stream()
                .map(RideResponse::fromRide)
                .collect(Collectors.toList());
    }

    public List<RideResponse> getPendingRides() {
        List<Ride> rides = rideRepository.findByStatus("REQUESTED");
        return rides.stream()
                .map(RideResponse::fromRide)
                .collect(Collectors.toList());
    }

    public RideResponse acceptRide(String rideId, String driverUsername) {
        User driver = authService.getUserByUsername(driverUsername);

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("REQUESTED")) {
            throw new BadRequestException("Ride is not in REQUESTED status");
        }

        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");

        Ride updated = rideRepository.save(ride);
        return RideResponse.fromRide(updated);
    }

    public RideResponse completeRide(String rideId, String username) {
        User user = authService.getUserByUsername(username);

        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        // only user or driver of this ride can complete it
        boolean isPassenger = ride.getUserId().equals(user.getId());
        boolean isDriver = ride.getDriverId() != null && ride.getDriverId().equals(user.getId());

        if (!isPassenger && !isDriver) {
            throw new BadRequestException("You are not authorized to complete this ride");
        }

        if (!ride.getStatus().equals("ACCEPTED")) {
            throw new BadRequestException("Ride must be ACCEPTED before completing");
        }

        ride.setStatus("COMPLETED");
        Ride updated = rideRepository.save(ride);
        return RideResponse.fromRide(updated);
    }
}


