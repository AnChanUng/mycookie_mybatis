package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.VisitorProfile;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Mapper
public interface VisitorProfileMapper extends CrudMapper<VisitorProfile, Long> {

    default Object idOf(VisitorProfile e) { return e.getId(); }

    // 방문자 번호로 닉네임 줄을 찾는다
    Optional<VisitorProfile> findByVisitorId(String visitorId);

    // 닉네임을 바꾸는 동안 같은 방문자의 줄을 잠그고 읽는다
    Optional<VisitorProfile> findForNicknameUpdate(@Param("id") String id);

    // 여러 방문자의 닉네임을 한 번에 읽는다
    List<VisitorProfile> findByVisitorIdIn(@Param("visitorIds") Collection<String> visitorIds);
}
