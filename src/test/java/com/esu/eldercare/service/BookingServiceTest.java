package com.esu.eldercare.service;

import com.esu.eldercare.dto.BookingDto;
import com.esu.eldercare.dto.BookingRequest;
import com.esu.eldercare.model.Booking;
import com.esu.eldercare.model.BookingStatus;
import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.BookingRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock BookingRepository bookingRepository;
    @Mock UserRepository userRepository;

    BookingService sut;

    @BeforeEach
    void setUp() {
        sut = new BookingService(bookingRepository, userRepository, new SimpleMeterRegistry());
    }

    @Test
    void create_validCaregiver_savesBooking() {
        User senior = User.builder().id(1L).fullName("Alice").role(Role.SENIOR).build();
        User caregiver = User.builder().id(2L).fullName("Bob").role(Role.CAREGIVER).build();

        given(userRepository.findById(1L)).willReturn(Optional.of(senior));
        given(userRepository.findById(2L)).willReturn(Optional.of(caregiver));
        given(bookingRepository.save(any())).willAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(5L);
            return b;
        });

        BookingRequest req = new BookingRequest();
        req.setCaregiverId(2L);
        req.setScheduledAt(OffsetDateTime.now().plusDays(1));
        req.setDurationMins(60);
        req.setServiceType("Daily check-in");

        BookingDto dto = sut.create(1L, req);

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.getStatus()).isEqualTo(BookingStatus.SCHEDULED);
        assertThat(dto.getCaregiverId()).isEqualTo(2L);
    }

    @Test
    void create_targetNotCaregiver_throwsBadRequest() {
        User senior = User.builder().id(1L).fullName("Alice").role(Role.SENIOR).build();
        User pharmacy = User.builder().id(3L).fullName("Pharm").role(Role.PHARMACY).build();

        given(userRepository.findById(1L)).willReturn(Optional.of(senior));
        given(userRepository.findById(3L)).willReturn(Optional.of(pharmacy));

        BookingRequest req = new BookingRequest();
        req.setCaregiverId(3L);
        req.setScheduledAt(OffsetDateTime.now().plusDays(1));
        req.setServiceType("Check-in");

        assertThatThrownBy(() -> sut.create(1L, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("not a caregiver");
    }

    @Test
    void cancel_alreadyCancelled_throwsException() {
        User senior = User.builder().id(1L).fullName("Alice").role(Role.SENIOR).build();
        User caregiver = User.builder().id(2L).fullName("Bob").role(Role.CAREGIVER).build();
        Booking booking = Booking.builder().id(5L).senior(senior).caregiver(caregiver)
                .status(BookingStatus.CANCELLED).build();

        given(bookingRepository.findById(5L)).willReturn(Optional.of(booking));

        assertThatThrownBy(() -> sut.cancel(5L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already cancelled");
    }
}
