package com.transport.ai.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TransportDataService {

    private final JdbcTemplate jdbcTemplate;

    public TransportDataService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String getDatabaseContext() {

        StringBuilder context = new StringBuilder();


        List<Map<String, Object>> vehicles =
                jdbcTemplate.queryForList(
                        "SELECT * FROM vehicles"
                );

        context.append("VEHICLES:\n");
        context.append(vehicles).append("\n\n");


        List<Map<String, Object>> drivers =
                jdbcTemplate.queryForList(
                        "SELECT * FROM drivers"
                );

        context.append("DRIVERS:\n");
        context.append(drivers).append("\n\n");


        List<Map<String, Object>> routes =
                jdbcTemplate.queryForList(
                        "SELECT * FROM routes"
                );

        context.append("ROUTES:\n");
        context.append(routes).append("\n\n");


        List<Map<String, Object>> trips =
                jdbcTemplate.queryForList(
                        "SELECT * FROM trips"
                );

        context.append("TRIPS:\n");
        context.append(trips).append("\n\n");

        
        List<Map<String, Object>> bookings =
                jdbcTemplate.queryForList(
                        "SELECT * FROM bookings"
                );

        context.append("BOOKINGS:\n");
        context.append(bookings).append("\n\n");

        return context.toString();
    }
}
