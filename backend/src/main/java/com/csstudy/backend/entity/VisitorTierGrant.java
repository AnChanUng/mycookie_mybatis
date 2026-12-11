package com.csstudy.backend.entity;
import lombok.*;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VisitorTierGrant {
    private String visitorId;
    private UserTier tier;
}
