package com.csstudy.backend.entity;
import lombok.*;
import java.time.Instant;
@Getter @NoArgsConstructor @AllArgsConstructor
public class MembershipRollout {
    private Long id;
    private Instant initializedAt;
}
