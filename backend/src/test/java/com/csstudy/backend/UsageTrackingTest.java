package com.csstudy.backend;

import com.csstudy.backend.entity.UsageEvent;
import com.csstudy.backend.mapper.UsageEventMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 접속자 수를 다른 시험과 섞지 않으려고 이 시험만의 설정으로 스프링을 따로 띄운다
@SpringBootTest(properties = "app.admin-key=test-admin-key")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UsageTrackingTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsageEventMapper events;

    private void track(String visitor, String type, String path, String detail) throws Exception {
        Map<String, String> body = new java.util.HashMap<>(Map.of("visitorId", visitor, "type", type, "path", path));
        if (detail != null) body.put("detail", detail);
        mvc.perform(post("/api/v1/track").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isNoContent());
    }

    @Test
    void wellFormedEventsAreStoredAndOthersAreDropped() throws Exception {
        track("visitor-a", "view", "/exam/hf", null);
        track("visitor-a", "view", "/exam/hf", null);
        track("visitor-b", "view", "/exam/hf", null);
        track("visitor-b", "exam", "/exam/hf", "exam");
        track("visitor-c", "bogus", "/exam/hf", null);   // 모르는 종류는 버린다
        track("visitor-c", "view", "no-slash", null);    // 경로 형식이 아니면 버린다
        track("clicker-1", "click", "/fun/mental", "open");

        List<UsageEvent> saved = events.findAll().stream().filter(e -> e.getVisitorId().startsWith("visitor-")).toList();
        assertThat(saved).hasSize(4).noneMatch(e -> e.getVisitorId().equals("visitor-c"));
        assertThat(saved).filteredOn(e -> e.getType().equals("view")).hasSize(3);
        assertThat(saved).filteredOn(e -> e.getType().equals("exam")).singleElement()
                .satisfies(e -> assertThat(e.getDetail()).isEqualTo("exam"));
        assertThat(events.findAll()).filteredOn(e -> e.getVisitorId().equals("clicker-1")).singleElement()
                .satisfies(e -> { assertThat(e.getType()).isEqualTo("click"); assertThat(e.getDetail()).isEqualTo("open"); });
    }

    @Test
    void presenceCountsDistinctVisitors() throws Exception {
        for (String visitor : new String[]{"here-1", "here-2", "here-1"}) {
            mvc.perform(post("/api/v1/presence").contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("visitorId", visitor))))
                    .andExpect(status().isOk());
        }
        mvc.perform(post("/api/v1/presence").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2));
    }

    @Test
    void finishedQuizzesCarryTheirScore() throws Exception {
        Map<String, Object> body = new java.util.HashMap<>(Map.of(
                "visitorId", "scorer01-browser", "type", "exam", "path", "/exam/koscom", "detail", "exam",
                "score", 28, "total", 35, "seconds", 1500, "device", "mobile"));
        mvc.perform(post("/api/v1/track").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
                .andExpect(status().isNoContent());
        // 맞힌 수가 문제 수보다 많으면 점수는 버리고 풀이 기록만 남긴다
        body.put("score", 99);
        mvc.perform(post("/api/v1/track").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
                .andExpect(status().isNoContent());

        List<UsageEvent> saved = events.findAll().stream().filter(e -> e.getVisitorId().equals("scorer01-browser")).toList();
        assertThat(saved).hasSize(2);
        assertThat(saved.get(0).getScore()).isEqualTo(28);
        assertThat(saved.get(0).getTotal()).isEqualTo(35);
        assertThat(saved.get(0).getSeconds()).isEqualTo(1500);
        assertThat(saved.get(0).getDevice()).isEqualTo("mobile");
        assertThat(saved.get(1).getScore()).isNull();
        assertThat(saved.get(1).getTotal()).isNull();
    }
}
