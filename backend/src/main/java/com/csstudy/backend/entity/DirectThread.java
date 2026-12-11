package com.csstudy.backend.entity;

import lombok.*;

@Getter @Setter @NoArgsConstructor
public class DirectThread {

    private Long id;
    private Long lowUser;
    private Long highUser;
    private Long requestedBy;
    private boolean friends;
}
