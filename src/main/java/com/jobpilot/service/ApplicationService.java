package com.jobpilot.service;

import com.jobpilot.dto.*;
import com.jobpilot.model.*;
import com.jobpilot.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepo;
    private final NoteRepository noteRepo;
    private final ReminderRepository reminderRepo;
    private final InterviewRoundRepository interviewRoundRepo;
    private final UserRepository userRepo;

    // ── List / Search ─────────────────────────────────────────

    public List<ApplicationDto.SummaryResponse> search(Long userId, String status, String source, String q) {
        return applicationRepo.search(userId, status, source, q)
                .stream()
                .map(this::toSummary)
                .collect(Collectors.toList());
    }

    // ── Get Single ────────────────────────────────────────────

    public ApplicationDto.Response getById(Long userId, Long applicationId) {
        Application app = findOwned(userId, applicationId);
        return toFullResponse(app);
    }

    // ── Create ────────────────────────────────────────────────

    @Transactional
    public ApplicationDto.Response create(Long userId, ApplicationDto.CreateRequest req) {
        User user = userRepo.getReferenceById(userId);
        Application app = Application.builder()
                .user(user)
                .company(req.getCompany())
                .role(req.getRole())
                .location(req.getLocation())
                .jobUrl(req.getJobUrl())
                .source(req.getSource() != null ? req.getSource() : "manual")
                .status(req.getStatus() != null ? req.getStatus() : "applied")
                .salaryRange(req.getSalaryRange())
                .appliedDate(req.getAppliedDate() != null ? req.getAppliedDate() : java.time.LocalDate.now())
                .build();
        return toFullResponse(applicationRepo.save(app));
    }

    // ── Update ────────────────────────────────────────────────

    @Transactional
    public ApplicationDto.Response update(Long userId, Long applicationId, ApplicationDto.UpdateRequest req) {
        Application app = findOwned(userId, applicationId);
        if (req.getCompany() != null) app.setCompany(req.getCompany());
        if (req.getRole() != null) app.setRole(req.getRole());
        if (req.getLocation() != null) app.setLocation(req.getLocation());
        if (req.getJobUrl() != null) app.setJobUrl(req.getJobUrl());
        if (req.getSource() != null) app.setSource(req.getSource());
        if (req.getStatus() != null) app.setStatus(req.getStatus());
        if (req.getSalaryRange() != null) app.setSalaryRange(req.getSalaryRange());
        if (req.getAppliedDate() != null) app.setAppliedDate(req.getAppliedDate());
        return toFullResponse(applicationRepo.save(app));
    }

    // ── Delete ────────────────────────────────────────────────

    @Transactional
    public void delete(Long userId, Long applicationId) {
        Application app = findOwned(userId, applicationId);
        applicationRepo.delete(app);
    }

    // ── Notes ─────────────────────────────────────────────────

    @Transactional
    public NoteDto.Response addNote(Long userId, Long applicationId, NoteDto.CreateRequest req) {
        Application app = findOwned(userId, applicationId);
        Note note = Note.builder()
                .application(app)
                .content(req.getContent())
                .build();
        note = noteRepo.save(note);
        return NoteDto.Response.builder()
                .id(note.getId())
                .content(note.getContent())
                .createdAt(note.getCreatedAt())
                .build();
    }

    @Transactional
    public void deleteNote(Long userId, Long applicationId, Long noteId) {
        findOwned(userId, applicationId);
        noteRepo.deleteById(noteId);
    }

    // ── Interview Rounds ──────────────────────────────────────

    @Transactional
    public InterviewRoundDto.Response addInterviewRound(Long userId, Long applicationId,
                                                         InterviewRoundDto.CreateRequest req) {
        Application app = findOwned(userId, applicationId);
        InterviewRound round = InterviewRound.builder()
                .application(app)
                .roundType(req.getRoundType())
                .scheduledAt(req.getScheduledAt())
                .outcome(req.getOutcome() != null ? req.getOutcome() : "pending")
                .notes(req.getNotes())
                .build();
        round = interviewRoundRepo.save(round);
        return toInterviewResponse(round);
    }

    // ── Reminders ─────────────────────────────────────────────

    @Transactional
    public ReminderDto.Response addReminder(Long userId, Long applicationId, ReminderDto.CreateRequest req) {
        Application app = findOwned(userId, applicationId);
        User user = userRepo.getReferenceById(userId);
        Reminder reminder = Reminder.builder()
                .application(app)
                .user(user)
                .remindAt(req.getRemindAt())
                .message(req.getMessage())
                .channel(req.getChannel() != null ? req.getChannel() : "email")
                .build();
        reminder = reminderRepo.save(reminder);
        return toReminderResponse(reminder);
    }

    // ── Analytics ─────────────────────────────────────────────

    public AnalyticsDto.Response getAnalytics(Long userId) {
        Map<String, Long> statusMap = new HashMap<>();
        applicationRepo.countByStatus(userId)
                .forEach(row -> statusMap.put((String) row[0], (Long) row[1]));

        Map<String, Long> sourceMap = new HashMap<>();
        applicationRepo.countBySource(userId)
                .forEach(row -> sourceMap.put((String) row[0], (Long) row[1]));

        long total = statusMap.values().stream().mapToLong(Long::longValue).sum();
        long interview = statusMap.getOrDefault("interview", 0L);
        long offer = statusMap.getOrDefault("offer", 0L);

        List<AnalyticsDto.MonthlyCount> trend = applicationRepo.monthlyTrend(userId)
                .stream()
                .map(row -> AnalyticsDto.MonthlyCount.builder()
                        .month((String) row[0])
                        .count((Long) row[1])
                        .build())
                .collect(Collectors.toList());

        return AnalyticsDto.Response.builder()
                .total(total)
                .applied(statusMap.getOrDefault("applied", 0L))
                .interview(interview)
                .offer(offer)
                .rejected(statusMap.getOrDefault("rejected", 0L))
                .wishlist(statusMap.getOrDefault("wishlist", 0L))
                .withdrawn(statusMap.getOrDefault("withdrawn", 0L))
                .interviewRate(total > 0 ? Math.round((double) interview / total * 1000.0) / 10.0 : 0)
                .offerRate(total > 0 ? Math.round((double) offer / total * 1000.0) / 10.0 : 0)
                .sourceBreakdown(AnalyticsDto.SourceBreakdown.builder()
                        .linkedin(sourceMap.getOrDefault("linkedin", 0L))
                        .naukri(sourceMap.getOrDefault("naukri", 0L))
                        .indeed(sourceMap.getOrDefault("indeed", 0L))
                        .internshala(sourceMap.getOrDefault("internshala", 0L))
                        .manual(sourceMap.getOrDefault("manual", 0L))
                        .other(sourceMap.getOrDefault("other", 0L))
                        .build())
                .monthlyTrend(trend)
                .build();
    }

    // ── Sync (Browser Extension) ──────────────────────────────

    @Transactional
    public ApplicationDto.SummaryResponse syncFromExtension(Long userId, SyncDto.InboundPayload payload) {
        ApplicationDto.CreateRequest req = new ApplicationDto.CreateRequest();
        req.setCompany(payload.getCompany());
        req.setRole(payload.getRole());
        req.setLocation(payload.getLocation());
        req.setJobUrl(payload.getJobUrl());
        req.setSource(payload.getSource());
        req.setSalaryRange(payload.getSalaryRange());
        ApplicationDto.Response created = create(userId, req);
        return toSummaryFromResponse(created);
    }

    // ── Helpers ───────────────────────────────────────────────

    private Application findOwned(Long userId, Long applicationId) {
        Application app = applicationRepo.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));
        if (!app.getUser().getId().equals(userId)) {
            throw new RuntimeException("Access denied");
        }
        return app;
    }

    private ApplicationDto.SummaryResponse toSummary(Application a) {
        boolean hasReminder = a.getReminders() != null &&
                a.getReminders().stream().anyMatch(r -> !r.getSent());
        return ApplicationDto.SummaryResponse.builder()
                .id(a.getId()).company(a.getCompany()).role(a.getRole())
                .location(a.getLocation()).source(a.getSource()).status(a.getStatus())
                .appliedDate(a.getAppliedDate()).hasReminder(hasReminder)
                .build();
    }

    private ApplicationDto.SummaryResponse toSummaryFromResponse(ApplicationDto.Response r) {
        return ApplicationDto.SummaryResponse.builder()
                .id(r.getId()).company(r.getCompany()).role(r.getRole())
                .location(r.getLocation()).source(r.getSource()).status(r.getStatus())
                .appliedDate(r.getAppliedDate()).hasReminder(false)
                .build();
    }

    private ApplicationDto.Response toFullResponse(Application a) {
        List<NoteDto.Response> notes = noteRepo.findByApplicationIdOrderByCreatedAtDesc(a.getId())
                .stream().map(n -> NoteDto.Response.builder()
                        .id(n.getId()).content(n.getContent()).createdAt(n.getCreatedAt()).build())
                .collect(Collectors.toList());

        List<ReminderDto.Response> reminders = reminderRepo.findByApplicationId(a.getId())
                .stream().map(this::toReminderResponse).collect(Collectors.toList());

        List<InterviewRoundDto.Response> rounds = interviewRoundRepo
                .findByApplicationIdOrderByScheduledAtAsc(a.getId())
                .stream().map(this::toInterviewResponse).collect(Collectors.toList());

        return ApplicationDto.Response.builder()
                .id(a.getId()).company(a.getCompany()).role(a.getRole())
                .location(a.getLocation()).jobUrl(a.getJobUrl()).source(a.getSource())
                .status(a.getStatus()).salaryRange(a.getSalaryRange())
                .appliedDate(a.getAppliedDate()).createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .notes(notes).reminders(reminders).interviewRounds(rounds)
                .build();
    }

    private ReminderDto.Response toReminderResponse(Reminder r) {
        return ReminderDto.Response.builder()
                .id(r.getId()).remindAt(r.getRemindAt()).message(r.getMessage())
                .channel(r.getChannel()).sent(r.getSent()).build();
    }

    private InterviewRoundDto.Response toInterviewResponse(InterviewRound r) {
        return InterviewRoundDto.Response.builder()
                .id(r.getId()).roundType(r.getRoundType()).scheduledAt(r.getScheduledAt())
                .outcome(r.getOutcome()).notes(r.getNotes()).createdAt(r.getCreatedAt()).build();
    }
}
