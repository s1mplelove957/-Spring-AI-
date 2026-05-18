package com.library.service;

import com.library.entity.LibSeat;
import com.library.entity.LibSeatBooking;

import java.time.LocalDate;
import java.util.List;

public interface SpaceService {
    List<LibSeat> getAvailableSeats(String roomName, LocalDate date, String timeSlot);
    LibSeatBooking bookSeat(String username, Long seatId, LocalDate date, String timeSlot);
    void cancelBooking(Long bookingId);
    List<LibSeatBooking> getUserBookings(String username);
    List<String> getRooms();
    List<LibSeat> getAllSeats(Long roomId);
    List<LibSeatBooking> getAllBookings();
    LibSeat saveSeat(LibSeat seat);
    void deleteSeat(Long seatId);
    void saveRoom(String name, Integer floor, String description);
}
