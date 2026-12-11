package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.ArcadeScore;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ArcadeScoreMapper extends CrudMapper<ArcadeScore, Long> {

    default Object idOf(ArcadeScore e) { return e.getId(); }


    // 점수가 같으면 먼저 세운 사람이 위에 선다
    // 점수가 클수록 좋은 게임의 3위까지
    List<ArcadeScore> findTop3ByGameOrderByScoreDescUpdatedAtAsc(String game);

    // 점수가 작을수록 좋은 게임의 3위까지
    List<ArcadeScore> findTop3ByGameOrderByScoreAscUpdatedAtAsc(String game);

    // 한 방문자의 그 게임 기록
    Optional<ArcadeScore> findByGameAndVisitorId(String game, String visitorId);

    // 같은 곳(IP)에서 한 순위판에 올린 기록 수
    long countByGameAndIpHash(String game, String ipHash);

    // 관리자용 전체 목록. 게임 이름순, 같은 게임 안에서는 최근 순
    List<ArcadeScore> findByOrderByGameAscUpdatedAtDesc();
}
