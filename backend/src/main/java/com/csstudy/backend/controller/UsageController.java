package com.csstudy.backend.controller;

import com.csstudy.backend.entity.UsageEvent;
import com.csstudy.backend.mapper.UsageEventMapper;
import com.csstudy.backend.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UsageController {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final Set<String> TYPES = Set.of("view", "exam", "click");
    private static final Set<String> DEVICES = Set.of("mobile", "desktop");

    private final UsageEventMapper usageEventMapper;
    private final PresenceService presenceService;

    // 누구나 호출하는 기록용 엔드포인트. 형식이 맞지 않으면 조용히 버린다
    @PostMapping("/track")
    public ResponseEntity<?> track(@RequestBody Map<String, Object> body) {
        String visitorId = str(body.get("visitorId"), 40);
        String type = str(body.get("type"), 16);
        String path = str(body.get("path"), 200);
        if (visitorId == null || path == null || !path.startsWith("/") || !TYPES.contains(type)) {
            return ResponseEntity.noContent().build();
        }
        // 점수는 맞힌 수가 문제 수를 넘지 않을 때만 받는다
        Integer total = num(body.get("total"), 1000);
        Integer score = num(body.get("score"), 1000);
        if (!"exam".equals(type) || total == null || score == null || total == 0 || score > total) {
            total = null;
            score = null;
        }
        String device = str(body.get("device"), 10);
        Instant now = Instant.now();
        usageEventMapper.save(UsageEvent.builder()
                .visitorId(visitorId)
                .type(type)
                .path(path)
                .detail(str(body.get("detail"), 60))
                .score(score)
                .total(total)
                .seconds(num(body.get("seconds"), 86400))
                .device(device != null && DEVICES.contains(device) ? device : null)
                .referrer(str(body.get("referrer"), 100))
                .day(now.atZone(KST).toLocalDate())
                .createdAt(now)
                .build());
        return ResponseEntity.noContent().build();
    }

    // 열어 둔 화면이 1분마다 호출한다. 최근에 신호를 보낸 방문자 수를 돌려준다
    @PostMapping("/presence")
    public Map<String, Object> presence(@RequestBody Map<String, Object> body) {
        presenceService.beat(str(body.get("visitorId"), 40));
        return Map.of("count", presenceService.count());
    }

    private static Integer num(Object value, int max) {
        if (!(value instanceof Number n)) return null;
        int v = n.intValue();
        return v < 0 || v > max ? null : v;
    }

    private static String str(Object value, int max) {
        if (!(value instanceof String s)) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        return t.length() > max ? t.substring(0, max) : t;
    }
}
