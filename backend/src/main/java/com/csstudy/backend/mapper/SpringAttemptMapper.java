package com.csstudy.backend.mapper;

import com.csstudy.backend.entity.SpringAttempt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface SpringAttemptMapper {

    int insert(SpringAttempt attempt);

    // 버전이 같을 때만 고치고 버전을 올린다. 고친 줄 수가 0이면 그 사이 다른 요청이 먼저 고친 것이다
    int updateChecked(SpringAttempt attempt);

    Optional<SpringAttempt> findById(String id);

    Optional<SpringAttempt> findByIdAndOwnerId(@Param("id") String id, @Param("ownerId") Long ownerId);

    // 내 답안을 최신순으로. 다음 쪽이 있는지 알도록 limit은 한 쪽 크기보다 하나 더 받는다
    List<SpringAttempt> findByOwnerIdAndQuestion(@Param("ownerId") Long ownerId, @Param("question") String question,
                                                 @Param("limit") int limit, @Param("offset") int offset);

    // 검수 대기 신고를 오래된 순으로
    List<SpringAttempt> findByStatus(@Param("status") String status, @Param("limit") int limit, @Param("offset") int offset);

    int deleteById(String id);
}
