package com.esu.eldercare.service;

import com.esu.eldercare.dto.PharmacyRequestDto;
import com.esu.eldercare.dto.PharmacyResponseDto;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.PharmacyRequest;
import com.esu.eldercare.model.PharmacyStatus;
import com.esu.eldercare.model.RequestType;
import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.PharmacyRequestRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class PharmacyServiceTest {

    @Mock PharmacyRequestRepository repo;
    @Mock UserRepository userRepository;

    PharmacyService sut;

    @BeforeEach
    void setUp() {
        sut = new PharmacyService(repo, userRepository, new SimpleMeterRegistry());
    }

    @Test
    void create_returnsSavedRequest() {
        User user = User.builder().id(1L).username("senior1").fullName("Senior One").role(Role.SENIOR).build();
        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(repo.save(any())).willAnswer(inv -> {
            PharmacyRequest pr = inv.getArgument(0);
            pr.setId(10L);
            return pr;
        });

        PharmacyRequestDto req = new PharmacyRequestDto();
        req.setMedicineName("Metformin 500mg");
        req.setQuantity(30);
        req.setRequestType(RequestType.REFILL);

        PharmacyResponseDto res = sut.create(1L, req);

        assertThat(res.getId()).isEqualTo(10L);
        assertThat(res.getStatus()).isEqualTo(PharmacyStatus.PENDING);
        assertThat(res.getRequestType()).isEqualTo(RequestType.REFILL);
    }

    @Test
    void updateStatus_unknownId_throwsNotFound() {
        given(repo.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> sut.updateStatus(999L, PharmacyStatus.READY))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
