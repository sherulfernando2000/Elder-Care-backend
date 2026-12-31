package com.esu.eldercare.service;

import com.esu.eldercare.dto.NotificationDto;
import com.esu.eldercare.model.Notification;
import com.esu.eldercare.model.NotificationCategory;
import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.NotificationRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository repo;
    @Mock UserRepository userRepository;

    NotificationService sut;

    @BeforeEach
    void setUp() {
        sut = new NotificationService(repo, userRepository, new SimpleMeterRegistry());
    }

    @Test
    void create_andMarkRead_updatesReadTimestamp() {
        User user = User.builder().id(1L).username("senior").role(Role.SENIOR).build();
        Notification n = Notification.builder()
                .id(7L).user(user).title("Reminder").body("Take pills")
                .category(NotificationCategory.REMINDER).read(false).build();

        given(repo.findById(7L)).willReturn(Optional.of(n));
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        NotificationDto dto = sut.markRead(7L);

        assertThat(dto.isRead()).isTrue();
        assertThat(dto.getReadAt()).isNotNull();
    }
}
