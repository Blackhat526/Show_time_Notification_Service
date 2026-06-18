package com.showtime.notification_service.repository;

import com.showtime.notification_service.entity.NotificationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for NotificationLog entity.
 */
@Repository
public interface NotificationLogRepository
        extends JpaRepository<NotificationLog, Long> {

    // ── By user ──
    List<NotificationLog> findByUserIdOrderByCreatedAtDesc(Long userId);

    // ── By event reference ──
    List<NotificationLog> findByEventReference(String eventReference);

    // ── Check if notification already sent (dedup) ──
    boolean existsByEventReferenceAndTypeAndStatus(
            String eventReference, String type, String status);

    // ── Failed notifications for retry ──
    List<NotificationLog> findByStatusAndRetryCountLessThan(
            String status, int maxRetry);

    // ── Count by type and status ──
    long countByTypeAndStatus(String type, String status);

    // ── Admin: paginated logs ──
    Page<NotificationLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // ── Cleanup old logs ──
    void deleteByCreatedAtBefore(LocalDateTime cutoff);
}