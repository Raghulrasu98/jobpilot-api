package com.jobpilot.repository;

import com.jobpilot.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUserIdOrderByAppliedDateDesc(Long userId);

    List<Application> findByUserIdAndStatusOrderByAppliedDateDesc(Long userId, String status);

    @Query("""
        SELECT a FROM Application a
        WHERE a.user.id = :userId
          AND (:status IS NULL OR a.status = :status)
          AND (:source IS NULL OR a.source = :source)
          AND (:q IS NULL OR LOWER(a.company) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR LOWER(a.role) LIKE LOWER(CONCAT('%', :q, '%'))
                          OR LOWER(a.location) LIKE LOWER(CONCAT('%', :q, '%')))
        ORDER BY a.appliedDate DESC
    """)
    List<Application> search(@Param("userId") Long userId,
                             @Param("status") String status,
                             @Param("source") String source,
                             @Param("q") String q);

    @Query("""
        SELECT a.status, COUNT(a) FROM Application a
        WHERE a.user.id = :userId
        GROUP BY a.status
    """)
    List<Object[]> countByStatus(@Param("userId") Long userId);

    @Query("""
        SELECT a.source, COUNT(a) FROM Application a
        WHERE a.user.id = :userId
        GROUP BY a.source
    """)
    List<Object[]> countBySource(@Param("userId") Long userId);

    @Query("""
        SELECT TO_CHAR(a.appliedDate, 'Mon YYYY'), COUNT(a)
        FROM Application a
        WHERE a.user.id = :userId
          AND a.appliedDate >= CURRENT_DATE - INTERVAL '6 months'
        GROUP BY TO_CHAR(a.appliedDate, 'Mon YYYY')
        ORDER BY MIN(a.appliedDate)
    """)
    List<Object[]> monthlyTrend(@Param("userId") Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);
}

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByApplicationIdOrderByCreatedAtDesc(Long applicationId);
}

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findByApplicationId(Long applicationId);

    @Query("""
        SELECT r FROM Reminder r
        WHERE r.user.id = :userId
          AND r.sent = false
          AND r.remindAt >= CURRENT_TIMESTAMP
        ORDER BY r.remindAt ASC
    """)
    List<Reminder> findUpcomingByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT r FROM Reminder r
        WHERE r.sent = false
          AND r.remindAt BETWEEN :from AND :to
    """)
    List<Reminder> findDueReminders(@Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to);
}

@Repository
public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {
    List<InterviewRound> findByApplicationIdOrderByScheduledAtAsc(Long applicationId);
}

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findByApplicationId(Long applicationId);
}

@Repository
public interface SyncLogRepository extends JpaRepository<SyncLog, Long> {
    List<SyncLog> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);
    boolean existsByUserIdAndRawPayloadContaining(Long userId, String jobUrl);
}
