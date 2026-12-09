package com.transport.ai.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class DatabaseTestController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseTestController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/database-test")
    public Map<String, Object> testDatabase() {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("vehicles",
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM vehicles", Integer.class));

        result.put("drivers",
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM drivers", Integer.class));

        result.put("routes",
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM routes", Integer.class));

        result.put("trips",
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM trips", Integer.class));

        result.put("bookings",
                jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM bookings", Integer.class));

        result.put("message", "Database connection successful!");

        return result;
    }
}
