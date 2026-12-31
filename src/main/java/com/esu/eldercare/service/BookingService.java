package com.esu.eldercare.service;

import com.esu.eldercare.dto.BookingDto;
import com.esu.eldercare.dto.BookingRequest;
import com.esu.eldercare.exception.ResourceNotFoundException;
import com.esu.eldercare.model.Booking;
import com.esu.eldercare.model.BookingStatus;
import com.esu.eldercare.model.Role;
import com.esu.eldercare.model.User;
import com.esu.eldercare.repository.BookingRepository;
import com.esu.eldercare.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for caregiver bookings.
 */
@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MeterRegistry meterRegistry;

    private Counter counter() {
        return Counter.builder("eldercare.requests")
                .tag("function", "booking")
                .description("Number of booking requests")
                .register(meterRegistry);
    }

    @Transactional
    public BookingDto create(Long seniorId, BookingRequest req) {
        counter().increment();
        User senior = userRepository.findById(seniorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", seniorId));
        User caregiver = userRepository.findById(req.getCaregiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Caregiver", req.getCaregiverId()));

        if (caregiver.getRole() != Role.CAREGIVER) {
            throw new IllegalArgumentException("Target user is not a caregiver");
        }

        Booking booking = Booking.builder()
                .senior(senior)
                .caregiver(caregiver)
                .scheduledAt(req.getScheduledAt())
                .durationMins(req.getDurationMins())
                .serviceType(req.getServiceType())
                .notes(req.getNotes())
                .build();

        return BookingDto.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingDto> listForSenior(Long seniorId) {
        counter().increment();
        return bookingRepository.findBySeniorIdOrderByScheduledAtDesc(seniorId)
                .stream().map(BookingDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDto> listForCaregiver(Long caregiverId) {
        counter().increment();
        return bookingRepository.findByCaregiverIdOrderByScheduledAtDesc(caregiverId)
                .stream().map(BookingDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookingDto> listAll() {
        counter().increment();
        return bookingRepository.findAllByOrderByScheduledAtDesc()
                .stream().map(BookingDto::from).toList();
    }

    @Transactional
    public BookingDto cancel(Long bookingId) {
        counter().increment();
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return BookingDto.from(bookingRepository.save(booking));
    }
}
