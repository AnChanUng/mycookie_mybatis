package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.NewsletterDailySet;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface NewsletterDailySetMapper extends CrudMapper<NewsletterDailySet, Long> {

    default Object idOf(NewsletterDailySet e) { return e.getId(); }
    default void beforeInsert(NewsletterDailySet e) { e.setUpdatedAt(LocalDateTime.now()); }
    default void beforeUpdate(NewsletterDailySet e) { e.setUpdatedAt(LocalDateTime.now()); }

    // day번째 세트
    Optional<NewsletterDailySet> findByDayNo(int dayNo);

    // 모든 세트를 day 순으로
    List<NewsletterDailySet> findAllByOrderByDayNoAsc();
}
