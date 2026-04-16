package com.coworking.repository;

import com.coworking.entity.Booking;
import com.coworking.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // -------------------------------------------------------
    // CRITICAL: Double-booking prevention query
    // Checks for overlapping bookings on the same desk and date
    // -------------------------------------------------------
    @Query("""
            SELECT b FROM Booking b
            WHERE b.desk.id = :deskId
              AND b.bookingDate = :bookingDate
              AND b.bookingStatus NOT IN ('CANCELLED')
              AND (b.startTime < :endTime AND b.endTime > :startTime)
            """)
    List<Booking> findOverlappingBookings(
            @Param("deskId") Long deskId,
            @Param("bookingDate") LocalDate bookingDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );

    // -------------------------------------------------------
    // Get all bookings by a specific user
    // -------------------------------------------------------
    List<Booking> findByUserId(Long userId);

    // -------------------------------------------------------
    // Get all bookings by status
    // -------------------------------------------------------
    List<Booking> findByBookingStatus(BookingStatus status);

    // -------------------------------------------------------
    // BONUS: JOIN Query — booking with desk and workspace details
    // -------------------------------------------------------
    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.user u
            JOIN FETCH b.desk d
            JOIN FETCH d.workspace w
            WHERE b.id = :bookingId
            """)
    Booking findBookingWithDetails(@Param("bookingId") Long bookingId);

    // -------------------------------------------------------
    // BONUS: JOIN Query — all bookings with full details
    // -------------------------------------------------------
    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.user u
            JOIN FETCH b.desk d
            JOIN FETCH d.workspace w
            """)
    List<Booking> findAllBookingsWithDetails();

    // -------------------------------------------------------
    // BONUS: JOIN Query — all bookings for a specific user
    // -------------------------------------------------------
    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.user u
            JOIN FETCH b.desk d
            JOIN FETCH d.workspace w
            WHERE u.id = :userId
            """)
    List<Booking> findBookingsByUserWithDetails(@Param("userId") Long userId);

    // -------------------------------------------------------
    // BONUS AGGREGATE: Total bookings per workspace
    // -------------------------------------------------------
    @Query("""
            SELECT d.workspace.id, d.workspace.workspaceName, COUNT(b)
            FROM Booking b
            JOIN b.desk d
            GROUP BY d.workspace.id, d.workspace.workspaceName
            """)
    List<Object[]> countBookingsPerWorkspace();

    // More granular aggregate: bookings per workspace by status
    @Query("""
            SELECT d.workspace.id, d.workspace.workspaceName, b.bookingStatus, COUNT(b)
            FROM Booking b
            JOIN b.desk d
            GROUP BY d.workspace.id, d.workspace.workspaceName, b.bookingStatus
            """)
    List<Object[]> countBookingsPerWorkspaceByStatus();
}
