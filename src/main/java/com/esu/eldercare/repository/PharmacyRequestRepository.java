package com.esu.eldercare.repository;

import com.esu.eldercare.model.PharmacyRequest;
import com.esu.eldercare.model.PharmacyStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PharmacyRequestRepository extends JpaRepository<PharmacyRequest, Long> {
    List<PharmacyRequest> findByRequesterId(Long requesterId);
    List<PharmacyRequest> findAllByOrderByCreatedAtDesc();
    List<PharmacyRequest> findByStatus(PharmacyStatus status);
}
