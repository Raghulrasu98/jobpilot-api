package com.jobpilot.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

// ── Note ─────────────────────────────────────────────────────
@Entity
@Table(name = "notes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Note {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}

// ── InterviewRound ────────────────────────────────────────────
@Entity
@Table(name = "interview_rounds")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class InterviewRound {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(name = "round_type", length = 50)
    private String roundType; // hr | technical | assignment | final | group_discussion

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(length = 30)
    @Builder.Default
    private String outcome = "pending"; // pending | passed | failed

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}

// ── Reminder ──────────────────────────────────────────────────
@Entity
@Table(name = "reminders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Reminder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "remind_at", nullable = false)
    private LocalDateTime remindAt;

    @Column(length = 500)
    private String message;

    @Column(length = 20, nullable = false)
    @Builder.Default
    private String channel = "email"; // email | whatsapp | push

    @Column(nullable = false)
    @Builder.Default
    private Boolean sent = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}

// ── Contact ───────────────────────────────────────────────────
@Entity
@Table(name = "contacts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class Contact {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String designation;

    @Column(length = 150)
    private String email;

    @Column(name = "linkedin_url", length = 500)
    private String linkedinUrl;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}

// ── SyncLog ───────────────────────────────────────────────────
@Entity
@Table(name = "sync_log")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class SyncLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 50)
    private String source; // linkedin | naukri | indeed

    @Column(name = "raw_payload", columnDefinition = "jsonb")
    private String rawPayload;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "pending"; // pending | processed | duplicate | failed

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
