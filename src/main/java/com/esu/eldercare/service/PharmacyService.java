package com.esu.eldercare.service;

import com.esu.eldercare.dto.PharmacyRequestDto;
import com.esu.eldercare.dto.PharmacyResponseDto;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.PharmacyRequest;
import com.esu.eldercare.model.PharmacyStatus;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.PharmacyRequestRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for pharmacy order/refill requests.
 */
@Service
@RequiredArgsConstructor
public class PharmacyService {

    private final PharmacyRequestRepository repo;
    private final UserRepository userRepository;
    private final MeterRegistry meterRegistry;

    private Counter counter() {
        return Counter.builder("eldercare.requests")
                .tag("function", "pharmacy")
                .description("Number of pharmacy requests")
                .register(meterRegistry);
    }

    @Transactional
    public PharmacyResponseDto create(Long userId, PharmacyRequestDto req) {
        counter().increment();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        PharmacyRequest entity = PharmacyRequest.builder()
                .requester(user)
                .medicineName(req.getMedicineName())
                .quantity(req.getQuantity())
                .requestType(req.getRequestType())
                .notes(req.getNotes())
                .build();

        return PharmacyResponseDto.from(repo.save(entity));
    }

    @Transactional(readOnly = true)
    public List<PharmacyResponseDto> listMine(Long userId) {
        counter().increment();
        return repo.findByRequesterId(userId).stream()
                .map(PharmacyResponseDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PharmacyResponseDto> listAll() {
        counter().increment();
        return repo.findAllByOrderByCreatedAtDesc().stream()
                .map(PharmacyResponseDto::from).toList();
    }

    @Transactional
    public PharmacyResponseDto updateStatus(Long id, PharmacyStatus newStatus) {
        counter().increment();
        PharmacyRequest entity = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PharmacyRequest", id));
        entity.setStatus(newStatus);
        return PharmacyResponseDto.from(repo.save(entity));
    }
}
