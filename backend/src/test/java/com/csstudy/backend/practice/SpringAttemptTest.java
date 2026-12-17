package com.csstudy.backend.practice;

import com.csstudy.backend.entity.User;
import com.csstudy.backend.entity.AccountRole.Role;
import com.csstudy.backend.exception.CookieErrorCode;
import com.csstudy.backend.exception.CookieException;
import com.csstudy.backend.mapper.SpringAttemptMapper;
import com.csstudy.backend.mapper.UserMapper;
import com.csstudy.backend.service.AuthService;
import com.csstudy.backend.service.RoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SpringAttemptTest {
    @Autowired SpringAttemptMapper attempts;
    @Autowired UserMapper users;

    @Test void historyAndReviewArePrivateAndRetrySafe() throws Exception {
        var mapper = new ObjectMapper().findAndRegisterModules();
        var auth = mock(AuthService.class);
        var roles = mock(RoleService.class);
        var api = new SpringAttemptController(attempts, new SpringWrittenPractice(mapper), auth, roles, mapper);
        var owner = new MockHttpServletRequest();
        var other = new MockHttpServletRequest();
        var user = users.save(User.builder().nickname("writer").password("test").build());
        var second = users.save(User.builder().nickname("reader").password("test").build());
        when(auth.requireUser(owner)).thenReturn(user);
        when(auth.requireUser(other)).thenReturn(second);
        var id = UUID.randomUUID();
        var submission = new SpringAttemptController.Save(id, "final 필드로 재할당을 막는다.");
        assertEquals(1, api.save("di", submission, owner).grade().score());
        assertEquals(id, api.save("di", submission, owner).id());
        assertEquals(1, api.history("di", 0, owner).items().size());
        assertTrue(api.history("di", 0, other).items().isEmpty());
        var comment = new SpringAttemptController.Comment("세 번째 기준을 확인해 주세요.");
        assertEquals(CookieErrorCode.SPRING_WRITTEN_ATTEMPT_NOT_FOUND,
            assertThrows(CookieException.class, () -> api.report(id, comment, other)).getErrorCode());
        assertEquals(CookieErrorCode.SPRING_WRITTEN_ATTEMPT_NOT_FOUND,
            assertThrows(CookieException.class, () -> api.delete(id, other)).getErrorCode());
        assertEquals(CookieErrorCode.SPRING_WRITTEN_ATTEMPT_DUPLICATED, assertThrows(CookieException.class,
            () -> api.save("di", new SpringAttemptController.Save(id, "다른 답안"), owner)).getErrorCode());
        assertTrue(api.pending(0, owner).items().isEmpty());
        api.report(id, comment, owner);
        assertEquals(CookieErrorCode.SPRING_WRITTEN_REPORT_CLOSED,
            assertThrows(CookieException.class, () -> api.report(id, comment, owner)).getErrorCode());
        assertEquals(id, api.pending(0, owner).items().get(0).id());
        var decision = new SpringAttemptController.Review("upheld", "근거가 확인됩니다.");
        when(roles.require(other, Role.ADMIN)).thenThrow(new CookieException(CookieErrorCode.ROLE_REQUIRED));
        assertEquals(CookieErrorCode.ROLE_REQUIRED,
            assertThrows(CookieException.class, () -> api.pending(0, other)).getErrorCode());
        assertEquals(CookieErrorCode.ROLE_REQUIRED,
            assertThrows(CookieException.class, () -> api.resolve(id, decision, other)).getErrorCode());
        api.resolve(id, decision, owner);
        assertEquals(CookieErrorCode.SPRING_WRITTEN_REPORT_CLOSED,
            assertThrows(CookieException.class, () -> api.resolve(id, decision, owner)).getErrorCode());
        assertEquals(decision.text(), api.history("di", 0, owner).items().get(0).review());
        assertTrue(api.pending(0, owner).items().isEmpty());
        api.delete(id, owner);
        assertTrue(api.history("di", 0, owner).items().isEmpty());
    }

    // 다른 요청이 먼저 고친 줄은 덮어쓰지 않는다(버전 확인)
    @Test void staleUpdateIsRejected() {
        var user = users.save(User.builder().nickname("stale-writer").password("test").build());
        var row = new com.csstudy.backend.entity.SpringAttempt();
        row.setId(UUID.randomUUID().toString());
        row.setOwnerId(user.getId());
        row.setVersion(0L);
        row.setQuestion("di");
        row.setAnswer("답");
        row.setGradeJson("{\"score\":0,\"items\":[]}");
        row.setCreated(java.time.Instant.now());
        row.setStatus("saved");
        attempts.insert(row);
        row.setStatus("pending");
        assertEquals(1, attempts.updateChecked(row));
        assertEquals(0, attempts.updateChecked(row));
    }
}
