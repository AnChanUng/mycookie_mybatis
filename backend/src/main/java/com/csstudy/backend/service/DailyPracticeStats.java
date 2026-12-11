package com.csstudy.backend.service;

import com.csstudy.backend.entity.DailyPracticeStat;
import com.csstudy.backend.mapper.DailyPracticeStatMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

// 학습 메일의 연습 화면 반응 집계(연 횟수, 끝까지 푼 횟수). 개인을 식별하는 값은 저장하지 않는다
@Service
@RequiredArgsConstructor
public class DailyPracticeStats {

    public enum Kind { OPEN, FINISH }

    private final DailyPracticeStatMapper repository;
    private final NewsletterDailySets sets;

    /** 있는 세트(day)일 때만 센다. 없는 세트면 false. */
    public boolean record(int day, Kind kind) {
        if (sets.find(day).isEmpty()) return false;
        if (increment(day, kind) == 0) {
            try {
                repository.save(DailyPracticeStat.builder().dayNo(day).opens(0).finishes(0).build());
            } catch (DataIntegrityViolationException ignored) {
                // 동시에 다른 요청이 먼저 만들었다
            }
            increment(day, kind);
        }
        return true;
    }

    private int increment(int day, Kind kind) {
        return kind == Kind.OPEN ? repository.addOpen(day) : repository.addFinish(day);
    }
}
