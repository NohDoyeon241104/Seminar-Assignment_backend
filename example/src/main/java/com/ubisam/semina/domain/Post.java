package com.ubisam.semina.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "example_post")
public class Post {

    @Id
    @GeneratedValue
    private Long id;

    private String title;
    private String content;
    private String author;

    // 검색용 (DB 저장 안됨)
    @Transient
    private String keyword;

    @Transient
    private Long postId;
}