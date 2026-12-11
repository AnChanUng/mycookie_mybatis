package com.csstudy.backend.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

// 계정에 붙는 권한. 닉네임은 바뀔 수 있으므로 계정 ID에 묶는다.
//   ADMIN: 관리자 API(신고 처리, 채팅 정리, 등급 조정), OWNER: 서비스 소유자, TEAM: 팀원
// 권한은 인터넷에서 줄 수 없고 홈서버의 관리자 키로만 준다(AccountAdminController, deploy/homeserver/account.sh)

@Getter @Setter @NoArgsConstructor
public class AccountRole {

    public enum Role { ADMIN, OWNER, TEAM }

    private Long id;

    private Long userId;

    private Role role;

    private Instant grantedAt;

    public AccountRole(Long userId, Role role) {
        this.userId = userId;
        this.role = role;
        this.grantedAt = Instant.now();
    }
}
