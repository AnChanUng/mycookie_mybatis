package com.csstudy.backend.reels;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.mapper.CrudMapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface InstagramReelMapper extends CrudMapper<InstagramReel, Long> {

    default Object idOf(InstagramReel e) { return e.getId(); }

    // 인스타그램 게시물 번호로 릴스 하나를 찾는다
    Optional<InstagramReel> findByMediaId(String mediaId);

    // 최신순으로 limit편
    List<InstagramReel> findAllByOrderByPublishedAtDesc(@Param("limit") int limit);
}
