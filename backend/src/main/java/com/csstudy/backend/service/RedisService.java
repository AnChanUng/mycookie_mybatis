package com.csstudy.backend.service;

import com.csstudy.backend.dto.StatsResponse;
import com.csstudy.backend.entity.Category;
import com.csstudy.backend.entity.Difficulty;
import com.csstudy.backend.mapper.CategoryMapper;
import com.csstudy.backend.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RedisService {

    private final QuestionMapper questionMapper;
    private final CategoryMapper categoryMapper;

    @Cacheable("stats")
    public StatsResponse getStats() {
        return refreshStats();
    }

    @CacheEvict(value = "stats", allEntries = true)
    public StatsResponse refreshStats() {
        long total = questionMapper.count();
        long studied = questionMapper.countByStudyCountGreaterThan(0);

        List<Category> categories = categoryMapper.findAll();
        Map<String, Long> byCategory = new HashMap<>();
        for (Category cat : categories) {
            long count = questionMapper.countByCategoryId(cat.getId());
            byCategory.put(cat.getSlug(), count);
        }

        Map<String, Long> byDifficulty = new HashMap<>();
        for (Difficulty diff : Difficulty.values()) {
            long count = questionMapper.countByDifficulty(diff);
            byDifficulty.put(diff.name(), count);
        }

        return StatsResponse.builder()
                .totalQuestions(total)
                .studiedQuestions(studied)
                .byCategory(byCategory)
                .byDifficulty(byDifficulty)
                .build();
    }
}
