package com.esu.eldercare.service;

import com.esu.eldercare.dto.ReminderDto;
import com.esu.eldercare.dto.ReminderRequest;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.Reminder;
import com.esu.eldercare.model.ReminderFrequency;
import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.ReminderRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for ReminderService.
 * Uses Mockito – no Spring context, no DB.
 */
@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock ReminderRepository reminderRepository;
    @Mock UserRepository     userRepository;

    ReminderService sut;

    @BeforeEach
    void setUp() {
        sut = new ReminderService(reminderRepository, userRepository, new SimpleMeterRegistry());
    }

    @Test
    void create_happyPath_returnsSavedReminder() {
        // given
        User user = User.builder().id(1L).username("alice").role(Role.SENIOR).build();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        Reminder saved = Reminder.builder()
                .id(10L).user(user)
                .medicineName("Aspirin").dosage("1 tablet")
                .reminderTime(LocalTime.of(8, 0))
                .frequency(ReminderFrequency.DAILY)
                .build();
        given(reminderRepository.save(any())).willReturn(saved);

        ReminderRequest req = new ReminderRequest();
        req.setMedicineName("Aspirin");
        req.setDosage("1 tablet");
        req.setReminderTime(LocalTime.of(8, 0));
        req.setFrequency(ReminderFrequency.DAILY);

        // when
        ReminderDto result = sut.create(1L, req);

        // then
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getMedicineName()).isEqualTo("Aspirin");
        then(reminderRepository).should().save(any(Reminder.class));
    }

    @Test
    void create_unknownUser_throwsResourceNotFoundException() {
        given(userRepository.findById(99L)).willReturn(Optional.empty());

        ReminderRequest req = new ReminderRequest();
        req.setMedicineName("X");
        req.setReminderTime(LocalTime.NOON);
        req.setFrequency(ReminderFrequency.DAILY);

        assertThatThrownBy(() -> sut.create(99L, req))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void markTaken_setsFields() {
        User user = User.builder().id(1L).username("alice").role(Role.SENIOR).build();
        Reminder reminder = Reminder.builder().id(5L).user(user)
                .medicineName("Metformin").reminderTime(LocalTime.NOON)
                .frequency(ReminderFrequency.DAILY).taken(false).build();

        given(reminderRepository.findById(5L)).willReturn(Optional.of(reminder));
        given(reminderRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

        ReminderDto result = sut.markTaken(5L);

        assertThat(result.isTaken()).isTrue();
        assertThat(result.getTakenAt()).isNotNull();
    }

    @Test
    void listForUser_returnsOrderedList() {
        User user = User.builder().id(1L).username("alice").role(Role.SENIOR).build();
        Reminder r1 = Reminder.builder().id(1L).user(user).medicineName("A")
                .reminderTime(LocalTime.of(8, 0)).frequency(ReminderFrequency.DAILY).build();
        Reminder r2 = Reminder.builder().id(2L).user(user).medicineName("B")
                .reminderTime(LocalTime.of(12, 0)).frequency(ReminderFrequency.DAILY).build();

        given(reminderRepository.findByUserIdOrderByReminderTimeAsc(1L))
                .willReturn(List.of(r1, r2));

        List<ReminderDto> result = sut.listForUser(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getMedicineName()).isEqualTo("A");
    }
}
