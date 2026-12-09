package com.transport.trip.controller;

import com.transport.trip.model.Trip;
import com.transport.trip.service.TripService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Trip createTrip(@Valid @RequestBody Trip trip) {
        return tripService.createTrip(trip);
    }


    @GetMapping
    public List<Trip> getAllTrips() {
        return tripService.getAllTrips();
    }


    @GetMapping("/{id}")
    public Trip getTripById(@PathVariable Long id) {
        return tripService.getTripById(id);
    }


    @GetMapping("/vehicle/{vehicleId}")
    public List<Trip> getTripsByVehicle(@PathVariable Long vehicleId) {
        return tripService.getTripsByVehicle(vehicleId);
    }


    @GetMapping("/driver/{driverId}")
    public List<Trip> getTripsByDriver(@PathVariable Long driverId) {
        return tripService.getTripsByDriver(driverId);
    }


    @GetMapping("/route/{routeId}")
    public List<Trip> getTripsByRoute(@PathVariable Long routeId) {
        return tripService.getTripsByRoute(routeId);
    }


    @GetMapping("/status/{status}")
    public List<Trip> getTripsByStatus(@PathVariable String status) {
        return tripService.getTripsByStatus(status);
    }

    @PutMapping("/{id}")
    public Trip updateTrip(
            @PathVariable Long id,
            @Valid @RequestBody Trip trip) {
        return tripService.updateTrip(id, trip);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTrip(@PathVariable Long id) {
        tripService.deleteTrip(id);
    }
}
