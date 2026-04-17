package com.coworking.config;

import com.coworking.entity.*;
import com.coworking.enums.*;
import com.coworking.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the H2 in-memory database with demo data on startup.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final DeskRepository deskRepository;
    private final AmenityRepository amenityRepository;

    public DataSeeder(UserRepository userRepository, WorkspaceRepository workspaceRepository,
                      DeskRepository deskRepository, AmenityRepository amenityRepository) {
        this.userRepository = userRepository;
        this.workspaceRepository = workspaceRepository;
        this.deskRepository = deskRepository;
        this.amenityRepository = amenityRepository;
    }

    @Override
    public void run(String... args) {
        log.info("Seeding demo data...");

        // ---- USERS ----
        userRepository.save(User.builder().name("Alice Admin").email("alice@cowork.com")
                .role(UserRole.ADMIN).phoneNumber("9000000001").password("1234").build());
        userRepository.save(User.builder().name("Bob Manager").email("bob@cowork.com")
                .role(UserRole.SPACE_MANAGER).phoneNumber("9000000002").password("1234").build());
        userRepository.save(User.builder().name("Charlie Member").email("charlie@cowork.com")
                .role(UserRole.MEMBER).phoneNumber("9000000003").password("1234").build());
        userRepository.save(User.builder().name("Diana Member").email("diana@cowork.com")
                .role(UserRole.MEMBER).phoneNumber("9000000004").password("1234").build());

        // ---- WORKSPACES (seed with correct counts directly) ----
        Workspace ws1 = workspaceRepository.save(Workspace.builder()
                .workspaceName("TechHub").location("Floor 1, Block A")
                .totalDesks(3).availableDesks(3).status(WorkspaceStatus.ACTIVE).build());

        Workspace ws2 = workspaceRepository.save(Workspace.builder()
                .workspaceName("Innovation Lab").location("Floor 2, Block B")
                .totalDesks(2).availableDesks(2).status(WorkspaceStatus.ACTIVE).build());

        // ---- DESKS ----
        deskRepository.save(Desk.builder().deskNumber("A-01").deskType(DeskType.HOT_DESK)
                .status(DeskStatus.AVAILABLE).workspace(ws1).build());
        deskRepository.save(Desk.builder().deskNumber("A-02").deskType(DeskType.HOT_DESK)
                .status(DeskStatus.AVAILABLE).workspace(ws1).build());
        deskRepository.save(Desk.builder().deskNumber("A-03").deskType(DeskType.DEDICATED_DESK)
                .status(DeskStatus.AVAILABLE).workspace(ws1).build());
        deskRepository.save(Desk.builder().deskNumber("B-01").deskType(DeskType.HOT_DESK)
                .status(DeskStatus.AVAILABLE).workspace(ws2).build());
        deskRepository.save(Desk.builder().deskNumber("B-02").deskType(DeskType.DEDICATED_DESK)
                .status(DeskStatus.AVAILABLE).workspace(ws2).build());

        // ---- AMENITIES ----
        amenityRepository.save(Amenity.builder().amenityName("WiFi").description("High-speed 1Gbps WiFi")
                .availabilityStatus(AmenityStatus.AVAILABLE).workspace(ws1).build());
        amenityRepository.save(Amenity.builder().amenityName("Projector").description("4K Projector")
                .availabilityStatus(AmenityStatus.AVAILABLE).workspace(ws1).build());
        amenityRepository.save(Amenity.builder().amenityName("Locker").description("Personal locker")
                .availabilityStatus(AmenityStatus.AVAILABLE).workspace(ws2).build());
        amenityRepository.save(Amenity.builder().amenityName("Meeting Room").description("8-seat conference room")
                .availabilityStatus(AmenityStatus.AVAILABLE).workspace(ws2).build());

        log.info("Seeded: {} users | {} workspaces | {} desks | {} amenities",
                userRepository.count(), workspaceRepository.count(),
                deskRepository.count(), amenityRepository.count());
        log.info("H2 Console: http://localhost:8080/h2-console");
        log.info("API Base  : http://localhost:8080/api");
    }
}
