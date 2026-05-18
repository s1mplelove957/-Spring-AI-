package com.library.controller.space;

import com.library.dto.request.SeatBookingRequest;
import com.library.dto.response.Result;
import com.library.entity.LibSeat;
import com.library.entity.LibSeatBooking;
import com.library.service.SpaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/space")
public class SpaceController {

    private final SpaceService spaceService;

    @GetMapping("/rooms")
    public Result<List<String>> getRooms() {
        List<String> rooms = spaceService.getRooms();
        return Result.success(rooms);
    }

    @GetMapping("/admin/rooms")
    public Result<List<java.util.Map<String, Object>>> getRoomList() {
        List<java.util.Map<String, Object>> rooms = ((com.library.service.impl.SpaceServiceImpl) spaceService).getRoomList();
        return Result.success(rooms);
    }

    @GetMapping("/seats")
    public Result<List<LibSeat>> getSeats(
            @RequestParam(required = false) String roomName,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String timeSlot) {
        LocalDate localDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        List<LibSeat> seats = spaceService.getAvailableSeats(roomName, localDate, timeSlot);
        return Result.success(seats);
    }

    @PostMapping("/book")
    public Result<LibSeatBooking> book(@Valid @RequestBody SeatBookingRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        LibSeatBooking booking = spaceService.bookSeat(authentication.getName(), request.getSeatId(), request.getBookingDate(), request.getTimeSlot());
        return Result.success(booking);
    }

    @PostMapping("/cancel/{bookingId}")
    public Result<Void> cancelBooking(@PathVariable Long bookingId) {
        spaceService.cancelBooking(bookingId);
        return Result.success();
    }

    @GetMapping("/my-bookings")
    public Result<List<LibSeatBooking>> getMyBookings() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        List<LibSeatBooking> bookings = spaceService.getUserBookings(authentication.getName());
        return Result.success(bookings);
    }

    @GetMapping("/admin/seats")
    public Result<List<LibSeat>> getAllSeats(@RequestParam(required = false) Long roomId) {
        List<LibSeat> seats = spaceService.getAllSeats(roomId);
        return Result.success(seats);
    }

    @GetMapping("/admin/bookings")
    public Result<List<LibSeatBooking>> getAllBookings() {
        List<LibSeatBooking> bookings = spaceService.getAllBookings();
        return Result.success(bookings);
    }

    @PostMapping("/admin/seats")
    public Result<LibSeat> saveSeat(@RequestBody LibSeat seat) {
        LibSeat saved = spaceService.saveSeat(seat);
        return Result.success(saved);
    }

    @PutMapping("/admin/seats")
    public Result<LibSeat> updateSeat(@RequestBody LibSeat seat) {
        LibSeat saved = spaceService.saveSeat(seat);
        return Result.success(saved);
    }

    @DeleteMapping("/admin/seats/{seatId}")
    public Result<Void> deleteSeat(@PathVariable Long seatId) {
        spaceService.deleteSeat(seatId);
        return Result.success();
    }

    @PostMapping("/admin/rooms")
    public Result<Void> saveRoom(
            @RequestParam String name,
            @RequestParam Integer floor,
            @RequestParam(required = false) String description) {
        spaceService.saveRoom(name, floor, description);
        return Result.success();
    }
}
