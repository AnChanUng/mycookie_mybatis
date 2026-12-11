package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.csstudy.backend.entity.NicknameClaim;

@Mapper
public interface NicknameClaimMapper extends CrudMapper<NicknameClaim, String> {

    default Object idOf(NicknameClaim e) { return e.getName(); }

    default boolean assignedId() { return true; }

    // 닉네임을 새로 잡는다. 같은 이름이 이미 있으면 기본 키가 겹쳐 DataIntegrityViolationException 이 난다
    void insertClaim(@Param("name") String name, @Param("owner") String owner);
}
