package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.NewsletterSubscriber;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface NewsletterSubscriberMapper extends CrudMapper<NewsletterSubscriber, Long> {

    default Object idOf(NewsletterSubscriber e) { return e.getId(); }
    default void beforeInsert(NewsletterSubscriber e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); }


    // 이메일로 구독자를 찾으면서 그 줄을 잠근다(같은 사람을 동시에 처리하지 않게)
    Optional<NewsletterSubscriber> findByEmailForUpdate(@Param("email") String email);

    // 확인 링크 해시로 구독자를 찾으면서 그 줄을 잠근다
    Optional<NewsletterSubscriber> findByConfirmHashForUpdate(@Param("hash") String hash);

    // 수신 거부 열쇠로 구독자를 찾는다
    Optional<NewsletterSubscriber> findByUnsubscribeKey(String key);

    // 그 상태인 구독자 수
    long countByStatus(NewsletterSubscriber.Status status);

    // 자리를 차지한 수: 구독 중인 사람 + 확인 링크가 아직 유효한 신청
    long countTaken(@Param("since") LocalDateTime since);

    // 확인 링크가 만료된 미확인 신청 삭제(예전에 수신 거부로 남겨 둔 행도 함께 정리)
    int deleteUnconfirmedBefore(@Param("before") LocalDateTime before);

    // 오늘 아직 받지 않은 구독자. 오래 못 받은 사람부터 limit명
    List<NewsletterSubscriber> dueOn(@Param("today") LocalDate today, @Param("limit") int limit);
}
