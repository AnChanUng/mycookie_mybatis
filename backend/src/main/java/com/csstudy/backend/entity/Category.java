package com.csstudy.backend.entity;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    private Long id;

    private String name;

    private String slug;

    private String description;

    private int displayOrder;

    private String iconEmoji;
}
