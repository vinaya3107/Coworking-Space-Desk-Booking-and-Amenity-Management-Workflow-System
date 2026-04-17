package com.coworking.controller;

import com.coworking.dto.request.BookingRequestDTO;
import com.coworking.dto.response.BookingResponseDTO;
import com.coworking.dto.response.WorkspaceBookingStatsDTO;
import com.coworking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * POST /api/bookings
     * Creates a booking with status REQUESTED.
     * Enforces: time validation, desk availability, double-booking prevention.
     */
    @PostMapping
    public ResponseEntity<BookingResponseDTO> createBooking(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @Valid @RequestBody BookingRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(requesterId, request));
    }

    /**
     * PUT /api/bookings/{id}/confirm
     * Transitions REQUESTED → CONFIRMED, desk → OCCUPIED
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<BookingResponseDTO> confirmBooking(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.confirmBooking(requesterId, id));
    }

    /**
     * PUT /api/bookings/{id}/cancel
     * Cancels booking, releases desk → AVAILABLE, increments workspace count
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponseDTO> cancelBooking(
            @RequestHeader(value = "X-User-Id", required = false) Long requesterId,
            @PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(requesterId, id));
    }

    /**
     * GET /api/bookings
     * Returns all bookings with full user + desk + workspace details (JOIN query)
     */
    @GetMapping
    public ResponseEntity<List<BookingResponseDTO>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    /**
     * GET /api/bookings/user/{userId}
     * Returns all bookings for a specific user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponseDTO>> getBookingsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getBookingsByUser(userId));
    }

    /**
     * GET /api/bookings/stats/workspace
     * BONUS: Aggregate query — total/confirmed/cancelled bookings per workspace
     */
    @GetMapping("/stats/workspace")
    public ResponseEntity<List<WorkspaceBookingStatsDTO>> getWorkspaceStats() {
        return ResponseEntity.ok(bookingService.getBookingStatsPerWorkspace());
    }
}
