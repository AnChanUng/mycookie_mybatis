package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.csstudy.backend.entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface UserMapper extends CrudMapper<User, Long> {

    default Object idOf(User e) { return e.getId(); }

    default void beforeInsert(User e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); }

    // 닉네임이 정확히 같은 계정
    Optional<User> findByNickname(String nickname);

    // 닉네임으로 찾으면서 그 줄을 잠근다(for update). 트랜잭션 안에서 부른다
    Optional<User> findByNicknameForUpdate(@Param("nickname") String nickname);

    // ID로 찾으면서 그 줄을 잠근다(for update). 트랜잭션 안에서 부른다
    Optional<User> findForUpdate(@Param("id") Long id);

    // 그 닉네임을 쓰는 계정이 있는지
    boolean existsByNickname(String nickname);

    // 닉네임에 part가 들어간 계정을 닉네임 순으로 9개까지(대소문자 구분 없음). %, _ 는 글자 그대로 찾는다
    default List<User> findTop9ByNicknameContainingIgnoreCaseOrderByNicknameAsc(String part) {
        String escaped = part.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return searchByNicknamePattern("%" + escaped + "%", 9);
    }

    // like 패턴(escape 글자는 !)에 맞는 계정을 닉네임 순으로 limit개까지
    List<User> searchByNicknamePattern(@Param("pattern") String pattern, @Param("limit") int limit);

    // 닉네임 목록에 드는 계정들. 목록이 비면 아무것도 돌려주지 않는다
    List<User> findByNicknameIn(@Param("nicknames") java.util.Collection<String> nicknames);

    // 인증을 마친 이메일로 계정 찾기
    Optional<User> findByEmail(String email);

    // 그 이메일을 쓰는 계정이 있는지
    boolean existsByEmail(String email);
}
