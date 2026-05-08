package com.jobpilot.controller;

import com.jobpilot.dto.*;
import com.jobpilot.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ── Auth Controller ───────────────────────────────────────────

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthDto.AuthResponse> register(@Valid @RequestBody AuthDto.RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDto.AuthResponse> login(@Valid @RequestBody AuthDto.LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}

// ── Application Controller ────────────────────────────────────

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
class ApplicationController {

    private final ApplicationService appService;

    @GetMapping
    public ResponseEntity<List<ApplicationDto.SummaryResponse>> list(
            Authentication auth,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(appService.search(userId(auth), status, source, q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationDto.Response> getOne(Authentication auth,
                                                           @PathVariable Long id) {
        return ResponseEntity.ok(appService.getById(userId(auth), id));
    }

    @PostMapping
    public ResponseEntity<ApplicationDto.Response> create(Authentication auth,
                                                           @Valid @RequestBody ApplicationDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appService.create(userId(auth), req));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApplicationDto.Response> update(Authentication auth,
                                                           @PathVariable Long id,
                                                           @RequestBody ApplicationDto.UpdateRequest req) {
        return ResponseEntity.ok(appService.update(userId(auth), id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        appService.delete(userId(auth), id);
        return ResponseEntity.noContent().build();
    }

    // ── Notes ────────────────────────────────────────────────

    @PostMapping("/{id}/notes")
    public ResponseEntity<NoteDto.Response> addNote(Authentication auth,
                                                      @PathVariable Long id,
                                                      @Valid @RequestBody NoteDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appService.addNote(userId(auth), id, req));
    }

    @DeleteMapping("/{id}/notes/{noteId}")
    public ResponseEntity<Void> deleteNote(Authentication auth,
                                            @PathVariable Long id,
                                            @PathVariable Long noteId) {
        appService.deleteNote(userId(auth), id, noteId);
        return ResponseEntity.noContent().build();
    }

    // ── Reminders ────────────────────────────────────────────

    @PostMapping("/{id}/reminders")
    public ResponseEntity<ReminderDto.Response> addReminder(Authentication auth,
                                                              @PathVariable Long id,
                                                              @Valid @RequestBody ReminderDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appService.addReminder(userId(auth), id, req));
    }

    // ── Interview Rounds ──────────────────────────────────────

    @PostMapping("/{id}/interviews")
    public ResponseEntity<InterviewRoundDto.Response> addInterview(Authentication auth,
                                                                     @PathVariable Long id,
                                                                     @RequestBody InterviewRoundDto.CreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appService.addInterviewRound(userId(auth), id, req));
    }

    // ── Analytics ────────────────────────────────────────────

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsDto.Response> analytics(Authentication auth) {
        return ResponseEntity.ok(appService.getAnalytics(userId(auth)));
    }

    private Long userId(Authentication auth) {
        return (Long) auth.getPrincipal();
    }
}

// ── Sync Controller (Browser Extension endpoint) ─────────────

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
class SyncController {

    private final ApplicationService appService;

    /**
     * Browser extension POSTs here whenever user clicks "Apply" on
     * Naukri, LinkedIn, Indeed etc.
     */
    @PostMapping("/capture")
    public ResponseEntity<ApplicationDto.SummaryResponse> capture(
            Authentication auth,
            @Valid @RequestBody SyncDto.InboundPayload payload) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appService.syncFromExtension(userId, payload));
    }
}
