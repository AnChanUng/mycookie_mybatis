package com.csstudy.backend;

import com.csstudy.backend.entity.AdminAuditLog;
import com.csstudy.backend.mapper.AdminAuditLogMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 관리자 작업(계정 생성, 권한 부여)은 기록으로 남는다. 비밀번호는 기록에 없다
@SpringBootTest(properties = "app.admin-key=audit-test-key-0123456789abcdef-xyz")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAuditTest {

    static final String KEY = "audit-test-key-0123456789abcdef-xyz";
    @Autowired MockMvc mvc;
    @Autowired AdminAuditLogMapper auditLogs;

    @Test
    void adminActionsAreLoggedWithoutSecrets() throws Exception {
        mvc.perform(post("/api/v1/admin/accounts").header("X-Admin-Key", KEY).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nickname\":\"admin31\",\"password\":\"never-logged-pass\",\"roles\":[\"ADMIN\"]}")).andExpect(status().isOk());
        mvc.perform(post("/api/v1/admin/roles").header("X-Admin-Key", KEY).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nickname\":\"admin31\",\"role\":\"TEAM\"}")).andExpect(status().isOk());

        var logged = auditLogs.findAll();
        assertThat(logged).extracting(AdminAuditLog::getAction).containsExactly("계정 생성", "권한 부여");
        assertThat(logged).extracting(AdminAuditLog::getActor).containsOnly("홈서버(관리자 키)");
        assertThat(logged).allSatisfy(a -> assertThat(a.getAction() + a.getActor() + a.getTarget()).doesNotContain("never-logged-pass"));
    }
}
