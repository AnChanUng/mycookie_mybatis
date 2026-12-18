package com.csstudy.backend.news;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.mapper.CrudMapper;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Mapper
public interface NewsArticleMapper extends CrudMapper<NewsArticle, Long> {

    default Object idOf(NewsArticle e) { return e.getId(); }

    // 조건(NewsQuery)에 맞는 글을 최신순으로 limit개. offset만큼 건너뛴다
    List<NewsArticle> search(NewsQuery query);

    // 조건(NewsQuery)에 맞는 글 수. limit, offset은 보지 않는다
    long countSearch(NewsQuery query);

    // 이 주소 해시의 글이 이미 있는지
    boolean existsByUrlHash(String urlHash);

    // 주소 해시로 글 하나를 찾는다
    Optional<NewsArticle> findByUrlHash(String urlHash);

    // 대표 이미지를 아직 찾아보지 않은 글(대표 이미지 칸을 만들기 전에 모은 글). 최근 글부터 조금씩 채운다
    boolean existsByImageCheckedIsNull();

    // 대표 이미지를 아직 찾아보지 않은 글을 최근 글부터 30개
    List<NewsArticle> findTop30ByImageCheckedIsNullOrderByPublishedAtDesc();

    // 새로 추가한 소스는 아직 글이 없으니 서버를 켤 때 한 번 바로 모은다
    boolean existsBySourceKey(String sourceKey);

    // 한 회사의 글을 최신순으로 limit개. offset만큼 건너뛴다
    List<NewsArticle> findByCompany(@Param("company") String company, @Param("limit") int limit, @Param("offset") int offset);

    // 한 회사의 글 수
    long countByCompany(String company);

    // 학습 메일의 오늘의 기술블로그: 구독자가 마지막으로 받은 글 다음에 수집된 최근 글 하나
    Optional<NewsArticle> findFirstByIdGreaterThanAndPublishedAtAfterOrderByIdAsc(@Param("id") long id, @Param("since") Instant since);

    // 학습 메일의 실무 사례: 제목에 오늘 질문의 낱말이 들어간 기술블로그 글을 최근 것부터 limit개.
    // 대소문자를 가려서 찾는다(ORM이 Platform 속 orm에 걸리지 않게)
    List<NewsArticle> findBySourceKeyInAndTitleContaining(@Param("keys") Collection<String> keys, @Param("word") String word, @Param("limit") int limit);

    // 학습 메일의 기업 소식: 기간 안에 올라온 뉴스룸 글을 최근 것부터 40개
    List<NewsArticle> findTop40BySourceKeyInAndPublishedAtAfterOrderByPublishedAtDesc(@Param("keys") Collection<String> keys, @Param("since") Instant since);
}
