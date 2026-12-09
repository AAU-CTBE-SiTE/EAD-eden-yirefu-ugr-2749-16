package com.transport.route.repository;

import com.transport.route.model.Route;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long> {

    List<Route> findByOrigin(String origin);

    List<Route> findByDestination(String destination);
}
