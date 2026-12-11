package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.NewsletterConcept;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Mapper
public interface NewsletterConceptMapper extends CrudMapper<NewsletterConcept, Long> {

    default Object idOf(NewsletterConcept e) { return e.getId(); }
    default void beforeInsert(NewsletterConcept e) { e.setUpdatedAt(LocalDateTime.now()); }
    default void beforeUpdate(NewsletterConcept e) { e.setUpdatedAt(LocalDateTime.now()); }

    // 주소 이름(slug)으로 개념 하나를 찾는다
    Optional<NewsletterConcept> findBySlug(String slug);

    // 주소 이름 여러 개에 해당하는 개념들. 빈 목록이면 아무것도 돌려주지 않는다
    List<NewsletterConcept> findBySlugIn(@Param("slugs") Collection<String> slugs);
}
