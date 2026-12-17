package com.csstudy.backend.practice;

import com.csstudy.backend.entity.AccountRole.Role;
import com.csstudy.backend.entity.SpringAttempt;
import com.csstudy.backend.exception.CookieErrorCode;
import com.csstudy.backend.exception.CookieException;
import com.csstudy.backend.mapper.SpringAttemptMapper;
import com.csstudy.backend.service.AuthService;
import com.csstudy.backend.service.RoleService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

// Spring 서술형 답안 이력. 로그인한 사람이 고른 답안만 저장하고, 오판이라 생각하면 신고해 관리자가 검수한다
@RestController
@RequestMapping("/api/v1/practice/spring-written")
class SpringAttemptController {
    private static final int PAGE_SIZE = 10;

    record Save(@NotNull UUID id, @NotBlank @Size(max = 2000) String answer) {}
    record Comment(@NotBlank @Size(max = 500) String text) {}
    record Review(@Pattern(regexp = "confirmed|upheld") @NotNull String decision,
                  @NotBlank @Size(max = 500) String text) {}
    record Entry(UUID id, String question, String prompt, Instant created, String answer,
                 SpringWrittenGrader.Grade grade, String status, String reason, String review) {}
    record Entries(List<Entry> items, boolean more) {}

    private final SpringAttemptMapper attempts;
    private final SpringWrittenPractice practice;
    private final AuthService auth;
    private final RoleService roles;
    private final ObjectMapper mapper;

    SpringAttemptController(SpringAttemptMapper attempts, SpringWrittenPractice practice,
                            AuthService auth, RoleService roles, ObjectMapper mapper) {
        this.attempts = attempts;
        this.practice = practice;
        this.auth = auth;
        this.roles = roles;
        this.mapper = mapper;
    }

    @ModelAttribute
    void privateResponse(HttpServletResponse response) {
        response.setHeader("Cache-Control", "private, no-store");
    }

    private Entry entry(SpringAttempt a) {
        try {
            return new Entry(UUID.fromString(a.getId()), a.getQuestion(), a.getPrompt(), a.getCreated(), a.getAnswer(),
                mapper.readValue(a.getGradeJson(), SpringWrittenGrader.Grade.class), a.getStatus(), a.getReason(), a.getReview());
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot read saved grade", ex);
        }
    }

    // 한 쪽보다 하나 더 받아 왔으면 다음 쪽이 있다
    private Entries entries(List<SpringAttempt> rows) {
        boolean more = rows.size() > PAGE_SIZE;
        return new Entries(rows.stream().limit(PAGE_SIZE).map(this::entry).toList(), more);
    }

    private static int offset(int page) {
        return Math.max(0, page) * PAGE_SIZE;
    }

    private SpringAttempt own(UUID id, HttpServletRequest request) {
        return attempts.findByIdAndOwnerId(id.toString(), auth.requireUser(request).getId())
            .orElseThrow(() -> new CookieException(CookieErrorCode.SPRING_WRITTEN_ATTEMPT_NOT_FOUND));
    }

    private void change(SpringAttempt attempt) {
        if (attempts.updateChecked(attempt) == 0) throw new OptimisticLockingFailureException("spring attempt changed");
        attempt.setVersion(attempt.getVersion() + 1);
    }

    @PostMapping("/{question}/attempts")
    @Transactional
    Entry save(@PathVariable String question, @Valid @RequestBody Save input,
               HttpServletRequest request) throws JsonProcessingException {
        var user = auth.requireUser(request);
        var prior = attempts.findByIdAndOwnerId(input.id.toString(), user.getId());
        if (prior.isPresent()) {
            var saved = prior.get();
            if (!saved.getQuestion().equals(question) || !saved.getAnswer().equals(input.answer))
                throw new CookieException(CookieErrorCode.SPRING_WRITTEN_ATTEMPT_DUPLICATED);
            return entry(saved);
        }
        var result = practice.grade(question, new SpringWrittenPractice.Answer(input.answer));
        var attempt = new SpringAttempt();
        attempt.setId(input.id.toString());
        attempt.setOwnerId(user.getId());
        attempt.setVersion(0L);
        attempt.setCreated(Instant.now());
        attempt.setQuestion(question);
        attempt.setPrompt(practice.questions().stream().filter(q -> q.id().equals(question)).findFirst().orElseThrow().prompt());
        attempt.setAnswer(input.answer);
        attempt.setGradeJson(mapper.writeValueAsString(result));
        attempt.setStatus("saved");
        attempts.insert(attempt);
        return entry(attempt);
    }

    @GetMapping("/{question}/attempts")
    Entries history(@PathVariable String question, @RequestParam(defaultValue = "0") int page,
                    HttpServletRequest request) {
        var user = auth.requireUser(request);
        return entries(attempts.findByOwnerIdAndQuestion(user.getId(), question, PAGE_SIZE + 1, offset(page)));
    }

    @DeleteMapping("/attempts/{id}")
    @Transactional
    void delete(@PathVariable UUID id, HttpServletRequest request) {
        attempts.deleteById(own(id, request).getId());
    }

    @PostMapping("/attempts/{id}/report")
    @Transactional
    Entry report(@PathVariable UUID id, @Valid @RequestBody Comment comment, HttpServletRequest request) {
        var attempt = own(id, request);
        if (!"saved".equals(attempt.getStatus())) throw new CookieException(CookieErrorCode.SPRING_WRITTEN_REPORT_CLOSED);
        attempt.setReason(comment.text.strip());
        attempt.setStatus("pending");
        change(attempt);
        return entry(attempt);
    }

    @GetMapping("/reports")
    Entries pending(@RequestParam(defaultValue = "0") int page, HttpServletRequest request) {
        roles.require(request, Role.ADMIN);
        return entries(attempts.findByStatus("pending", PAGE_SIZE + 1, offset(page)));
    }

    @PostMapping("/reports/{id}")
    @Transactional
    Entry resolve(@PathVariable UUID id, @Valid @RequestBody Review review, HttpServletRequest request) {
        roles.require(request, Role.ADMIN);
        var attempt = attempts.findById(id.toString())
            .orElseThrow(() -> new CookieException(CookieErrorCode.SPRING_WRITTEN_ATTEMPT_NOT_FOUND));
        if (!"pending".equals(attempt.getStatus())) throw new CookieException(CookieErrorCode.SPRING_WRITTEN_REPORT_CLOSED);
        attempt.setStatus(review.decision);
        attempt.setReview(review.text.strip());
        change(attempt);
        return entry(attempt);
    }
}
