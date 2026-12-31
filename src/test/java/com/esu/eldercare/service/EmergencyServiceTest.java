package com.esu.eldercare.service;

import com.esu.eldercare.dto.EmergencyRequestDto;
import com.esu.eldercare.dto.EmergencyResponseDto;
import com.esu.eldercare.model.AlertType;
import com.esu.eldercare.model.EmergencyRequest;
import com.esu.eldercare.model.EmergencyStatus;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.EmergencyRequestRepository;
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
class EmergencyServiceTest {

    @Mock EmergencyRequestRepository repo;
    @Mock UserRepository userRepository;

    EmergencyService sut;

    @BeforeEach
    void setUp() {
        sut = new EmergencyService(repo, userRepository, new SimpleMeterRegistry());
    }

    @Test
    void create_usesReferenceProxyAndReturnsOpenAlert() {
        User proxy = User.builder().id(1L).build();
        given(userRepository.getReferenceById(1L)).willReturn(proxy);
        given(repo.save(any())).willAnswer(inv -> {
            EmergencyRequest e = inv.getArgument(0);
            e.setId(42L);
            return e;
        });

        EmergencyRequestDto req = new EmergencyRequestDto();
        req.setAlertType(AlertType.FALL);
        req.setLocation("Room 101");

        EmergencyResponseDto res = sut.create(1L, req);

        assertThat(res.getId()).isEqualTo(42L);
        assertThat(res.getRequesterId()).isEqualTo(1L);
        assertThat(res.getStatus()).isEqualTo(EmergencyStatus.OPEN);
    }

    @Test
    void updateStatus_resolved_setsResolvedAt() {
        User user = User.builder().id(1L).build();
        EmergencyRequest entity = EmergencyRequest.builder()
                .id(42L).requester(user).alertType(AlertType.MEDICAL)
                .status(EmergencyStatus.OPEN).build();

        given(repo.findById(42L)).willReturn(Optional.of(entity));
        given(repo.save(any())).willAnswer(inv -> inv.getArgument(0));

        EmergencyResponseDto res = sut.updateStatus(42L, EmergencyStatus.RESOLVED);

        assertThat(res.getStatus()).isEqualTo(EmergencyStatus.RESOLVED);
        assertThat(res.getResolvedAt()).isNotNull();
    }
}
