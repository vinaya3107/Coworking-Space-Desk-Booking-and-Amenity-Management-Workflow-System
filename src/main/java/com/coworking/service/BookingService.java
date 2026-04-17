package com.coworking.service;

import com.coworking.dto.request.BookingRequestDTO;
import com.coworking.dto.response.BookingResponseDTO;
import com.coworking.dto.response.WorkspaceBookingStatsDTO;
import com.coworking.entity.Booking;
import com.coworking.entity.Desk;
import com.coworking.entity.User;
import com.coworking.enums.BookingStatus;
import com.coworking.enums.DeskStatus;
import com.coworking.exception.BookingConflictException;
import com.coworking.exception.BusinessException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final UserService userService;
    private final DeskService deskService;
    private final WorkspaceService workspaceService;

    public BookingService(BookingRepository bookingRepository,
                          UserService userService,
                          DeskService deskService,
                          WorkspaceService workspaceService) {
        this.bookingRepository = bookingRepository;
        this.userService = userService;
        this.deskService = deskService;
        this.workspaceService = workspaceService;
    }

    // ==============================================================
    // CREATE BOOKING
    // ==============================================================
    @Transactional
    public BookingResponseDTO createBooking(Long requesterId, BookingRequestDTO request) {
        log.info("Creating booking for userId={} deskId={} date={}",
                request.getUserId(), request.getDeskId(), request.getBookingDate());

        userService.verifyRole(requesterId, com.coworking.enums.UserRole.MEMBER, "Only MEMBER can create bookings.");

        // 1. Validate time range (startTime < endTime, duration 1-12 hrs)
        validateTimeRange(request.getStartTime(), request.getEndTime());

        // 2. Fetch user and desk — throws 404 if not found
        User user = userService.getUserEntityById(request.getUserId());
        Desk desk = deskService.getDeskEntityById(request.getDeskId());

        // 3. Desk must be AVAILABLE
        if (desk.getStatus() != DeskStatus.AVAILABLE) {
            throw new BusinessException(
                    "Desk '" + desk.getDeskNumber() + "' is not available. Current status: " + desk.getStatus());
        }

        // 4. CRITICAL: Check for overlapping bookings on the same desk + date
        List<Booking> conflicts = bookingRepository.findOverlappingBookings(
                request.getDeskId(),
                request.getBookingDate(),
                request.getStartTime(),
                request.getEndTime()
        );
        if (!conflicts.isEmpty()) {
            throw new BookingConflictException(
                    "Desk already booked for this time slot. " +
                    "Desk: " + desk.getDeskNumber() +
                    " | Date: " + request.getBookingDate() +
                    " | Time: " + request.getStartTime() + " - " + request.getEndTime());
        }

        // 5. Build the booking entity — status defaults to REQUESTED
        Booking booking = Booking.builder()
                .user(user)
                .desk(desk)
                .bookingDate(request.getBookingDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .bookingStatus(BookingStatus.REQUESTED)
                .build();

        // 6. Update desk → RESERVED and decrement workspace available desks
        deskService.updateDeskStatus(desk.getId(), DeskStatus.RESERVED);
        workspaceService.decrementAvailableDesks(desk.getWorkspace().getId());

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created id={} status=REQUESTED", saved.getId());

        // Reload with full joins for the response
        Booking full = bookingRepository.findBookingWithDetails(saved.getId());
        return toResponseDTO(full);
    }

    // ==============================================================
    // CONFIRM BOOKING  (REQUESTED → CONFIRMED)
    // ==============================================================
    @Transactional
    public BookingResponseDTO confirmBooking(Long requesterId, Long bookingId) {
        log.info("Confirming booking id={}", bookingId);
        userService.verifyRole(requesterId, com.coworking.enums.UserRole.SPACE_MANAGER, "Only SPACE_MANAGER can confirm bookings.");

        Booking booking = getBookingEntityById(bookingId);

        if (booking.getBookingStatus() != BookingStatus.REQUESTED) {
            throw new BusinessException(
                    "Only REQUESTED bookings can be confirmed. Current status: " + booking.getBookingStatus());
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        deskService.updateDeskStatus(booking.getDesk().getId(), DeskStatus.OCCUPIED);

        Booking saved = bookingRepository.save(booking);
        Booking full = bookingRepository.findBookingWithDetails(saved.getId());
        return toResponseDTO(full);
    }

    // ==============================================================
    // CANCEL BOOKING — releases desk back to AVAILABLE
    // ==============================================================
    @Transactional
    public BookingResponseDTO cancelBooking(Long requesterId, Long bookingId) {
        log.info("Cancelling booking id={}", bookingId);

        Booking booking = getBookingEntityById(bookingId);

        if (requesterId != null && !booking.getUser().getId().equals(requesterId)) {
            // Check if requester is at least a Space Manager. If not, they can't cancel another user's booking.
            userService.verifyRole(requesterId, com.coworking.enums.UserRole.SPACE_MANAGER, "You can only cancel your own bookings unless you are a Space Manager.");
        }

        if (booking.getBookingStatus() == BookingStatus.COMPLETED
                || booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException(
                    "Cannot cancel a booking with status: " + booking.getBookingStatus());
        }

        Long workspaceId = booking.getDesk().getWorkspace().getId();
        Long deskId = booking.getDesk().getId();

        booking.setBookingStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        // Release desk → AVAILABLE and increment workspace count
        deskService.updateDeskStatus(deskId, DeskStatus.AVAILABLE);
        workspaceService.incrementAvailableDesks(workspaceId);

        Booking full = bookingRepository.findBookingWithDetails(saved.getId());
        return toResponseDTO(full);
    }

    // ==============================================================
    // GET ALL BOOKINGS (with full JOIN)
    // ==============================================================
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getAllBookings() {
        return bookingRepository.findAllBookingsWithDetails()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ==============================================================
    // GET BOOKINGS BY USER
    // ==============================================================
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getBookingsByUser(Long userId) {
        userService.getUserEntityById(userId); // validates user exists
        return bookingRepository.findBookingsByUserWithDetails(userId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ==============================================================
    // BONUS AGGREGATE: Total bookings per workspace
    // ==============================================================
    @Transactional(readOnly = true)
    public List<WorkspaceBookingStatsDTO> getBookingStatsPerWorkspace() {
        List<Object[]> rawStats = bookingRepository.countBookingsPerWorkspaceByStatus();
        Map<Long, WorkspaceBookingStatsDTO> statsMap = new LinkedHashMap<>();

        for (Object[] row : rawStats) {
            Long workspaceId = (Long) row[0];
            String workspaceName = (String) row[1];
            BookingStatus status = (BookingStatus) row[2];
            Long count = (Long) row[3];

            statsMap.computeIfAbsent(workspaceId, id -> WorkspaceBookingStatsDTO.builder()
                    .workspaceId(id)
                    .workspaceName(workspaceName)
                    .totalBookings(0L)
                    .confirmedBookings(0L)
                    .cancelledBookings(0L)
                    .build());

            WorkspaceBookingStatsDTO stats = statsMap.get(workspaceId);
            stats.setTotalBookings(stats.getTotalBookings() + count);
            if (status == BookingStatus.CONFIRMED) stats.setConfirmedBookings(count);
            else if (status == BookingStatus.CANCELLED) stats.setCancelledBookings(count);
        }

        return new ArrayList<>(statsMap.values());
    }

    // ==============================================================
    // PRIVATE HELPERS
    // ==============================================================

    private Booking getBookingEntityById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
    }

    /**
     * Business rules:
     *  - startTime must be strictly before endTime
     *  - duration >= 1 hour and <= 12 hours
     */
    private void validateTimeRange(LocalTime startTime, LocalTime endTime) {
        if (!startTime.isBefore(endTime)) {
            throw new BusinessException("Start time must be before end time.");
        }
        long durationMinutes = Duration.between(startTime, endTime).toMinutes();
        if (durationMinutes < 60) {
            throw new BusinessException("Minimum booking duration is 1 hour (got " + durationMinutes + " minutes).");
        }
        if (durationMinutes > 720) {
            throw new BusinessException("Maximum booking duration is 12 hours.");
        }
    }

    /**
     * Maps a Booking (with eagerly loaded user/desk/workspace via JOIN FETCH) to DTO.
     */
    private BookingResponseDTO toResponseDTO(Booking booking) {
        Desk desk = booking.getDesk();
        User user = booking.getUser();

        return BookingResponseDTO.builder()
                .id(booking.getId())
                .userId(user.getId())
                .userName(user.getName())
                .userEmail(user.getEmail())
                .deskId(desk.getId())
                .deskNumber(desk.getDeskNumber())
                .deskType(desk.getDeskType().name())
                .workspaceId(desk.getWorkspace().getId())
                .workspaceName(desk.getWorkspace().getWorkspaceName())
                .workspaceLocation(desk.getWorkspace().getLocation())
                .bookingDate(booking.getBookingDate())
                .startTime(booking.getStartTime())
                .endTime(booking.getEndTime())
                .bookingStatus(booking.getBookingStatus())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }
}
