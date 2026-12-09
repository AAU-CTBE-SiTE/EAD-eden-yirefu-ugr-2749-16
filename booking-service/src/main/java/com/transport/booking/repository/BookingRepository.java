package com.transport.booking.repository;

import com.transport.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByPassengerId(Long passengerId);

    List<Booking> findByTripId(Long tripId);

    List<Booking> findByStatus(String status);

    List<Booking> findBySeatNumber(String seatNumber);
}
