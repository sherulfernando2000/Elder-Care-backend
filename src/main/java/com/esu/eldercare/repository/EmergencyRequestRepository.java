package com.esu.eldercare.repository;

import com.esu.eldercare.model.EmergencyRequest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EmergencyRequestRepository extends JpaRepository<EmergencyRequest, Long> {

    List<EmergencyRequest> findByRequesterId(Long requesterId);

    /** Lightweight query – selects only open/acknowledged alerts ordered by urgency (newest first). */
    @Query("SELECT e FROM EmergencyRequest e WHERE e.status <> com.esu.eldercare.model.EmergencyStatus.RESOLVED ORDER BY e.createdAt DESC")
    List<EmergencyRequest> findActive();

    List<EmergencyRequest> findAllByOrderByCreatedAtDesc();
}
