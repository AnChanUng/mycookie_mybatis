package com.csstudy.backend.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.HashSet;
import java.util.Set;

@Repository @RequiredArgsConstructor
public class ExistingVisitorRepository {
    private final JdbcTemplate jdbc;

    // Use ID projections: a visit-only browser is eligible even without a nickname or solved problem.
    // 표 이름은 아래에 적어 둔 것만 쓴다(바깥에서 받은 값을 SQL에 붙이지 않는다)
    public Set<String> findAllKnownVisitorIds() {
        Set<String> ids = new HashSet<>();
        for (String table : new String[]{"usage_events", "visitor_solved", "visitor_profiles", "visitor_tier_grants",
                "lounge_messages", "duel_players", "arcade_scores", "cohort_memberships", "question_reports", "donations"}) {
            ids.addAll(jdbc.queryForList("select distinct visitor_id from " + table
                    + " where visitor_id is not null", String.class));
        }
        for (String table : new String[]{"promotion_attempts", "tier_awards"}) {
            jdbc.queryForList("select distinct subject_key from " + table
                    + " where subject_key like 'visitor:%'", String.class)
                    .forEach(key -> ids.add(key.substring("visitor:".length())));
        }
        ids.removeIf(id -> id.isBlank() || id.length() > 40);
        return ids;
    }
}
