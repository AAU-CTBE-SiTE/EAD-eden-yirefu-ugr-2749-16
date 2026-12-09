package com.transport.route.controller;
import com.transport.route.model.Route;
import com.transport.route.service.RouteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Route createRoute(@Valid @RequestBody Route route) {
        return routeService.createRoute(route);
    }


    @GetMapping
    public List<Route> getAllRoutes() {
        return routeService.getAllRoutes();
    }


    @GetMapping("/{id}")
    public Route getRouteById(@PathVariable Long id) {
        return routeService.getRouteById(id);
    }


    @GetMapping("/origin/{origin}")
    public List<Route> getRoutesByOrigin(@PathVariable String origin) {
        return routeService.getRoutesByOrigin(origin);
    }


    @GetMapping("/destination/{destination}")
    public List<Route> getRoutesByDestination(@PathVariable String destination) {
        return routeService.getRoutesByDestination(destination);
    }


    @PutMapping("/{id}")
    public Route updateRoute(
            @PathVariable Long id,
            @Valid @RequestBody Route route) {

        return routeService.updateRoute(id, route);
    }


    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRoute(@PathVariable Long id) {
        routeService.deleteRoute(id);
    }
}

