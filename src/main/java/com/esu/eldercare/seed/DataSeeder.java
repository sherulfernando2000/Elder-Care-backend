package com.esu.eldercare.seed;

import com.esu.eldercare.model.*;
import com.esu.eldercare.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Synthetic data seeder – activated with Spring profile "seed".
 *
 * Creates:
 *  - 4 default test accounts (one per role)
 *  - 106 seniors, 50 caregivers, 30 pharmacy users, 10 admins (200 users total)
 *  - Reminders, pharmacy requests, bookings, emergency alerts, notifications
 *
 * NOTE: This contains only fictional / generated data. No real patient data.
 */
@Component
@Profile("seed")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ReminderRepository reminderRepository;
    private final PharmacyRequestRepository pharmacyRepo;
    private final BookingRepository bookingRepository;
    private final EmergencyRequestRepository emergencyRepo;
    private final NotificationRepository notificationRepo;
    private final PasswordEncoder passwordEncoder;

    private final Faker faker = new Faker(Locale.ENGLISH);
    private final Random random = new Random(42);

    // ── Default test accounts per role ───────────────────────────────────
    private static final String DEFAULT_PASSWORD = "Password123!";
    private static final Map<String, Role> DEFAULT_ACCOUNTS = Map.of(
            "senior.test",    Role.SENIOR,
            "caregiver.test", Role.CAREGIVER,
            "pharmacy.test",  Role.PHARMACY,
            "admin.test",     Role.ADMIN
    );

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("[Seeder] Database already seeded – skipping.");
            return;
        }

        log.info("[Seeder] Starting synthetic data generation …");

        // 1 – Default test accounts
        List<User> defaults = createDefaultAccounts();

        // 2 – Bulk users (196 + 4 defaults = 200 total users)
        List<User> seniors    = createUsers(Role.SENIOR,    106);
        List<User> caregivers = createUsers(Role.CAREGIVER,  50);
        List<User> pharmacy   = createUsers(Role.PHARMACY,   30);
        List<User> admins     = createUsers(Role.ADMIN,      10);

        List<User> allSeniors    = concat(filterByRole(defaults, Role.SENIOR), seniors);
        List<User> allCaregivers = concat(filterByRole(defaults, Role.CAREGIVER), caregivers);

        // 3 – Reminders (3-6 per senior)
        seedReminders(allSeniors);

        // 4 – Pharmacy requests (1-4 per senior/caregiver)
        seedPharmacyRequests(allSeniors);

        // 5 – Bookings (1-3 per senior)
        seedBookings(allSeniors, allCaregivers);

        // 6 – Emergency requests (small number – high value)
        seedEmergency(allSeniors);

        // 7 – Notifications
        seedNotifications(allSeniors);
        seedNotifications(allCaregivers);

        log.info("[Seeder] Done. Total users: {}", userRepository.count());
        log.info("[Seeder] Default test accounts:");
        DEFAULT_ACCOUNTS.forEach((u, r) ->
                log.info("  username={} role={} password={}", u, r, DEFAULT_PASSWORD));
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private List<User> createDefaultAccounts() {
        List<User> created = new ArrayList<>();
        DEFAULT_ACCOUNTS.forEach((username, role) -> {
            User u = User.builder()
                    .username(username)
                    .email(username + "@eldercare.test")
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .fullName(faker.name().fullName())
                    .role(role)
                    .build();
            created.add(userRepository.save(u));
        });
        return created;
    }

    private List<User> createUsers(Role role, int count) {
        List<User> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String rawUsername = role.name().toLowerCase() + "_" + i + "_" + faker.internet().slug();
            String username = rawUsername.substring(0, Math.min(rawUsername.length(), 50));
            User u = User.builder()
                    .username(username)
                    .email(username + "@eldercare.test")
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .fullName(faker.name().fullName())
                    .role(role)
                    .build();
            list.add(userRepository.save(u));
        }
        return list;
    }

    private void seedReminders(List<User> seniors) {
        String[] medicines = {"Aspirin", "Metformin", "Lisinopril", "Atorvastatin",
                "Omeprazole", "Amlodipine", "Metoprolol", "Warfarin", "Furosemide"};
        for (User senior : seniors) {
            int count = 3 + random.nextInt(4);
            for (int i = 0; i < count; i++) {
                Reminder r = Reminder.builder()
                        .user(senior)
                        .medicineName(medicines[random.nextInt(medicines.length)])
                        .dosage(faker.number().numberBetween(1, 3) + " tablet(s)")
                        .reminderTime(LocalTime.of(random.nextInt(14) + 7, random.nextInt(60)))
                        .frequency(ReminderFrequency.values()[random.nextInt(ReminderFrequency.values().length)])
                        .notes(faker.lorem().sentence())
                        .build();
                reminderRepository.save(r);
            }
        }
        log.info("[Seeder] Reminders created.");
    }

    private void seedPharmacyRequests(List<User> seniors) {
        String[] meds = {"Metformin 500mg", "Lisinopril 10mg", "Aspirin 81mg", "Omeprazole 20mg"};
        for (User senior : seniors) {
            int count = 1 + random.nextInt(4);
            for (int i = 0; i < count; i++) {
                PharmacyRequest req = PharmacyRequest.builder()
                        .requester(senior)
                        .medicineName(meds[random.nextInt(meds.length)])
                        .quantity(1 + random.nextInt(90))
                        .requestType(random.nextBoolean() ? RequestType.ORDER : RequestType.REFILL)
                        .status(PharmacyStatus.values()[random.nextInt(PharmacyStatus.values().length)])
                        .notes(faker.lorem().sentence())
                        .build();
                pharmacyRepo.save(req);
            }
        }
        log.info("[Seeder] Pharmacy requests created.");
    }

    private void seedBookings(List<User> seniors, List<User> caregivers) {
        String[] services = {"Daily check-in", "Medication reminder", "Physical therapy", "Meal prep", "Companionship"};
        for (User senior : seniors) {
            int count = 1 + random.nextInt(3);
            for (int i = 0; i < count; i++) {
                User caregiver = caregivers.get(random.nextInt(caregivers.size()));
                OffsetDateTime when = OffsetDateTime.now()
                        .plusDays(random.nextInt(30) - 10);
                Booking b = Booking.builder()
                        .senior(senior)
                        .caregiver(caregiver)
                        .scheduledAt(when)
                        .durationMins(30 + random.nextInt(5) * 30)
                        .serviceType(services[random.nextInt(services.length)])
                        .status(BookingStatus.values()[random.nextInt(BookingStatus.values().length)])
                        .notes(faker.lorem().sentence())
                        .build();
                bookingRepository.save(b);
            }
        }
        log.info("[Seeder] Bookings created.");
    }

    private void seedEmergency(List<User> seniors) {
        AlertType[] types = AlertType.values();
        int count = Math.min(seniors.size(), 30);
        for (int i = 0; i < count; i++) {
            User senior = seniors.get(random.nextInt(seniors.size()));
            EmergencyRequest e = EmergencyRequest.builder()
                    .requester(senior)
                    .alertType(types[random.nextInt(types.length)])
                    .location("Room " + (100 + random.nextInt(300)))
                    .status(EmergencyStatus.values()[random.nextInt(EmergencyStatus.values().length)])
                    .build();
            emergencyRepo.save(e);
        }
        log.info("[Seeder] Emergency requests created.");
    }

    private void seedNotifications(List<User> users) {
        NotificationCategory[] cats = NotificationCategory.values();
        for (User user : users) {
            int count = 2 + random.nextInt(5);
            for (int i = 0; i < count; i++) {
                Notification n = Notification.builder()
                        .user(user)
                        .title(faker.lorem().sentence(4))
                        .body(faker.lorem().paragraph())
                        .category(cats[random.nextInt(cats.length)])
                        .read(random.nextBoolean())
                        .build();
                notificationRepo.save(n);
            }
        }
        log.info("[Seeder] Notifications created.");
    }

    @SafeVarargs
    private <T> List<T> concat(List<T>... lists) {
        List<T> result = new ArrayList<>();
        for (List<T> l : lists) result.addAll(l);
        return result;
    }

    private List<User> filterByRole(List<User> users, Role role) {
        return users.stream().filter(u -> u.getRole() == role).toList();
    }
}
