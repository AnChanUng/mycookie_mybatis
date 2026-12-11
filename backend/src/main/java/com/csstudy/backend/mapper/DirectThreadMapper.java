package com.csstudy.backend.mapper;
import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.DirectThread;
import java.util.*;
@Mapper
public interface DirectThreadMapper extends CrudMapper<DirectThread, Long> {

    default Object idOf(DirectThread e) { return e.getId(); }

    // 두 사람 사이의 대화방(번호가 작은 쪽이 low)
    Optional<DirectThread> findByLowUserAndHighUser(Long low, Long high);
    // 그 사람이 낀 대화방 모두. 최근에 만든 것부터
    List<DirectThread> findByLowUserOrHighUserOrderByIdDesc(Long low, Long high);
    // DB에서 지금 값을 다시 읽는다. 같은 트랜잭션에서 앞서 읽어 둔 결과(1차 캐시)를 쓰지 않는다
    Optional<DirectThread> reload(Long id);
}
