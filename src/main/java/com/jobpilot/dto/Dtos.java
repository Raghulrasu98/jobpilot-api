package com.jobpilot.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// ── Auth ──────────────────────────────────────────────────────

public class AuthDto {

    @Getter @Setter
    public static class RegisterRequest {
        @NotBlank @Size(min = 2, max = 100)
        private String name;
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;
    }

    @Getter @Setter
    public static class LoginRequest {
        @NotBlank @Email
        private String email;
        @NotBlank
        private String password;
    }

    @Getter @Setter @Builder
    public static class AuthResponse {
        private String token;
        private String name;
        private String email;
        private String plan;
    }
}

// ── Application ───────────────────────────────────────────────

public class ApplicationDto {

    @Getter @Setter
    public static class CreateRequest {
        @NotBlank @Size(max = 150)
        private String company;
        @NotBlank @Size(max = 150)
        private String role;
        private String location;
        private String jobUrl;
        private String source;     // linkedin | naukri | indeed | internshala | manual
        private String status;     // defaults to "applied"
        private String salaryRange;
        private LocalDate appliedDate;
    }

    @Getter @Setter
    public static class UpdateRequest {
        private String company;
        private String role;
        private String location;
        private String jobUrl;
        private String source;
        @Pattern(regexp = "applied|interview|offer|rejected|wishlist|withdrawn",
                 message = "Invalid status value")
        private String status;
        private String salaryRange;
        private LocalDate appliedDate;
    }

    @Getter @Setter @Builder
    public static class Response {
        private Long id;
        private String company;
        private String role;
        private String location;
        private String jobUrl;
        private String source;
        private String status;
        private String salaryRange;
        private LocalDate appliedDate;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private List<NoteDto.Response> notes;
        private List<ReminderDto.Response> reminders;
        private List<InterviewRoundDto.Response> interviewRounds;
    }

    @Getter @Setter @Builder
    public static class SummaryResponse {
        private Long id;
        private String company;
        private String role;
        private String location;
        private String source;
        private String status;
        private LocalDate appliedDate;
        private boolean hasReminder;
    }
}

// ── Note ──────────────────────────────────────────────────────

public class NoteDto {
    @Getter @Setter
    public static class CreateRequest {
        @NotBlank
        private String content;
    }

    @Getter @Setter @Builder
    public static class Response {
        private Long id;
        private String content;
        private LocalDateTime createdAt;
    }
}

// ── Reminder ──────────────────────────────────────────────────

public class ReminderDto {
    @Getter @Setter
    public static class CreateRequest {
        @NotNull
        private LocalDateTime remindAt;
        private String message;
        private String channel; // email | whatsapp | push
    }

    @Getter @Setter @Builder
    public static class Response {
        private Long id;
        private LocalDateTime remindAt;
        private String message;
        private String channel;
        private Boolean sent;
    }
}

// ── Interview Round ───────────────────────────────────────────

public class InterviewRoundDto {
    @Getter @Setter
    public static class CreateRequest {
        private String roundType;
        private LocalDateTime scheduledAt;
        private String outcome;
        private String notes;
    }

    @Getter @Setter @Builder
    public static class Response {
        private Long id;
        private String roundType;
        private LocalDateTime scheduledAt;
        private String outcome;
        private String notes;
        private LocalDateTime createdAt;
    }
}

// ── Analytics ─────────────────────────────────────────────────

public class AnalyticsDto {
    @Getter @Setter @Builder
    public static class Response {
        private long total;
        private long applied;
        private long interview;
        private long offer;
        private long rejected;
        private long wishlist;
        private long withdrawn;
        private double interviewRate;
        private double offerRate;
        private SourceBreakdown sourceBreakdown;
        private List<MonthlyCount> monthlyTrend;
    }

    @Getter @Setter @Builder
    public static class SourceBreakdown {
        private long linkedin;
        private long naukri;
        private long indeed;
        private long internshala;
        private long manual;
        private long other;
    }

    @Getter @Setter @Builder
    public static class MonthlyCount {
        private String month;
        private long count;
    }
}

// ── Sync (Browser Extension) ──────────────────────────────────

public class SyncDto {
    @Getter @Setter
    public static class InboundPayload {
        @NotBlank
        private String source;
        @NotBlank
        private String company;
        @NotBlank
        private String role;
        private String location;
        private String jobUrl;
        private String salaryRange;
    }
}
