package com.transport.booking.service;

import com.transport.booking.model.Booking;
import com.transport.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;

    public BookingService(BookingRepository bookingRepository) {
        this.bookingRepository = bookingRepository;
    }


    public Booking createBooking(Booking booking) {
        return bookingRepository.save(booking);
    }


    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }


    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found with ID: " + id));
    }

    public List<Booking> getBookingsByPassenger(Long passengerId) {
        return bookingRepository.findByPassengerId(passengerId);
    }


    public List<Booking> getBookingsByTrip(Long tripId) {
        return bookingRepository.findByTripId(tripId);
    }

    public List<Booking> getBookingsByStatus(String status) {
        return bookingRepository.findByStatus(status);
    }


    public List<Booking> getBookingsBySeat(String seatNumber) {
        return bookingRepository.findBySeatNumber(seatNumber);
    }


    public Booking updateBooking(Long id, Booking updatedBooking) {

        Booking existingBooking = getBookingById(id);

        existingBooking.setPassengerId(updatedBooking.getPassengerId());
        existingBooking.setTripId(updatedBooking.getTripId());
        existingBooking.setBookingDate(updatedBooking.getBookingDate());
        existingBooking.setSeatNumber(updatedBooking.getSeatNumber());
        existingBooking.setStatus(updatedBooking.getStatus());

        return bookingRepository.save(existingBooking);
    }


    public void deleteBooking(Long id) {
        Booking booking = getBookingById(id);
        bookingRepository.delete(booking);
    }
}
