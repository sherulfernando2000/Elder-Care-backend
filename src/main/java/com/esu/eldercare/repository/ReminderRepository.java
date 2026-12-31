package com.esu.eldercare.repository;

import com.esu.eldercare.model.Reminder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByUserId(Long userId);
    List<Reminder> findByUserIdOrderByReminderTimeAsc(Long userId);
}
