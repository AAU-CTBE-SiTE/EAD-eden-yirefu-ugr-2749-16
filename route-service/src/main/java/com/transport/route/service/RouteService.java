package com.transport.route.service;

import com.transport.route.model.Route;
import com.transport.route.repository.RouteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RouteService {

    private final RouteRepository routeRepository;

    public RouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }


    public Route createRoute(Route route) {
        return routeRepository.save(route);
    }


    public List<Route> getAllRoutes() {
        return routeRepository.findAll();
    }


    public Route getRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Route not found with ID: " + id));
    }


    public List<Route> getRoutesByOrigin(String origin) {
        return routeRepository.findByOrigin(origin);
    }


    public List<Route> getRoutesByDestination(String destination) {
        return routeRepository.findByDestination(destination);
    }

    public Route updateRoute(Long id, Route updatedRoute) {

        Route existingRoute = getRouteById(id);

        existingRoute.setOrigin(updatedRoute.getOrigin());
        existingRoute.setDestination(updatedRoute.getDestination());
        existingRoute.setDistanceKm(updatedRoute.getDistanceKm());
        existingRoute.setEstimatedDurationMinutes(
                updatedRoute.getEstimatedDurationMinutes());
        existingRoute.setStatus(updatedRoute.getStatus());

        return routeRepository.save(existingRoute);
    }


    public void deleteRoute(Long id) {
        Route route = getRouteById(id);
        routeRepository.delete(route);
    }
}

