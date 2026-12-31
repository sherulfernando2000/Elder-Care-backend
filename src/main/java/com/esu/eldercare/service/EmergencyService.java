package com.esu.eldercare.service;

import com.esu.eldercare.dto.EmergencyRequestDto;
import com.esu.eldercare.dto.EmergencyResponseDto;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.EmergencyRequest;
import com.esu.eldercare.model.EmergencyStatus;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.EmergencyRequestRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Emergency assistance service.
 * The create path is kept as thin as possible (single INSERT) to minimize latency.
 */
@Service
@RequiredArgsConstructor
public class EmergencyService {

    private final EmergencyRequestRepository repo;
    private final UserRepository userRepository;
    private final MeterRegistry meterRegistry;

    private Counter counter() {
        return Counter.builder("eldercare.requests")
                .tag("function", "emergency")
                .description("Number of emergency requests")
                .register(meterRegistry);
    }

    /**
     * Fast path: creates an emergency alert.
     * Only a single DB INSERT – no joins, no extra queries.
     */
    @Transactional
    public EmergencyResponseDto create(Long userId, EmergencyRequestDto req) {
        counter().increment();
        // Use getById proxy to avoid extra SELECT – the FK is all we need for insert
        User proxy = userRepository.getReferenceById(userId);

        EmergencyRequest entity = EmergencyRequest.builder()
                .requester(proxy)
                .alertType(req.getAlertType())
                .location(req.getLocation())
                .build();

        EmergencyRequest saved = repo.save(entity);
        return EmergencyResponseDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<EmergencyResponseDto> listAll() {
        counter().increment();
        return repo.findAllByOrderByCreatedAtDesc()
                .stream().map(EmergencyResponseDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<EmergencyResponseDto> listMine(Long userId) {
        counter().increment();
        return repo.findByRequesterId(userId)
                .stream().map(EmergencyResponseDto::from).toList();
    }

    @Transactional
    public EmergencyResponseDto updateStatus(Long id, EmergencyStatus newStatus) {
        counter().increment();
        EmergencyRequest entity = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmergencyRequest", id));
        entity.setStatus(newStatus);
        if (newStatus == EmergencyStatus.RESOLVED) {
            entity.setResolvedAt(OffsetDateTime.now());
        }
        return EmergencyResponseDto.from(repo.save(entity));
    }
}
