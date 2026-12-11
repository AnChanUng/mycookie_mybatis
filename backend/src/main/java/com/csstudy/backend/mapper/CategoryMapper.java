package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.Category;

import java.util.Optional;

@Mapper
public interface CategoryMapper extends CrudMapper<Category, Long> {

    default Object idOf(Category e) { return e.getId(); }

    // slug 로 과목 하나를 찾는다
    Optional<Category> findBySlug(String slug);

    // 그 slug 를 쓰는 과목이 있는지
    boolean existsBySlug(String slug);
}
