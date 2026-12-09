package com.transport.trip.service;

import com.transport.trip.model.Trip;
import com.transport.trip.repository.TripRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TripService {

    private final TripRepository tripRepository;

    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }


    public Trip createTrip(Trip trip) {

        if (!trip.getArrivalTime().isAfter(trip.getDepartureTime())) {
            throw new IllegalArgumentException(
                    "Arrival time must be after departure time");
        }

        return tripRepository.save(trip);
    }


    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }


    public Trip getTripById(Long id) {
        return tripRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Trip not found with ID: " + id));
    }


    public List<Trip> getTripsByVehicle(Long vehicleId) {
        return tripRepository.findByVehicleId(vehicleId);
    }


    public List<Trip> getTripsByDriver(Long driverId) {
        return tripRepository.findByDriverId(driverId);
    }


    public List<Trip> getTripsByRoute(Long routeId) {
        return tripRepository.findByRouteId(routeId);
    }


    public List<Trip> getTripsByStatus(String status) {
        return tripRepository.findByStatus(status);
    }


    public Trip updateTrip(Long id, Trip updatedTrip) {

        Trip existingTrip = getTripById(id);

        if (!updatedTrip.getArrivalTime()
                .isAfter(updatedTrip.getDepartureTime())) {
            throw new IllegalArgumentException(
                    "Arrival time must be after departure time");
        }

        existingTrip.setVehicleId(updatedTrip.getVehicleId());
        existingTrip.setDriverId(updatedTrip.getDriverId());
        existingTrip.setRouteId(updatedTrip.getRouteId());
        existingTrip.setDepartureTime(updatedTrip.getDepartureTime());
        existingTrip.setArrivalTime(updatedTrip.getArrivalTime());
        existingTrip.setStatus(updatedTrip.getStatus());

        return tripRepository.save(existingTrip);
    }


    public void deleteTrip(Long id) {
        Trip trip = getTripById(id);
        tripRepository.delete(trip);
    }
}

