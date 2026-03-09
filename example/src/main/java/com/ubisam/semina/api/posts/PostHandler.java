package com.ubisam.semina.api.posts;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.rest.core.annotation.HandleAfterCreate;
import org.springframework.data.rest.core.annotation.HandleBeforeCreate;
import org.springframework.data.rest.core.annotation.HandleBeforeDelete;
import org.springframework.data.rest.core.annotation.HandleBeforeSave;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.stereotype.Component;

import com.ubisam.semina.domain.Post;

import io.u2ware.common.data.jpa.repository.query.JpaSpecificationBuilder;
import io.u2ware.common.data.rest.core.annotation.HandleBeforeRead;

@Component
@RepositoryEventHandler
public class PostHandler {

    @HandleBeforeCreate
    public void beforeCreate(Post post) {
        System.out.println("[beforeCreate] " + post);
    }

    @HandleAfterCreate
    public void afterCreate(Post post) {
        System.out.println("[afterCreate] " + post);
    }

    @HandleBeforeRead
    public void beforeSearch(Post post, Specification<Post> spec) {
        System.out.println("[beforeSearch] " + post);

        JpaSpecificationBuilder<Post> query = JpaSpecificationBuilder.of(Post.class);
        query.where()
            .and().eq("id", post.getPostId())
            .and().like("title", post.getKeyword())
            .and().like("content", post.getKeyword())
            .build(spec);
    }

    @HandleBeforeSave
    public void beforeSave(Post post) {
        System.out.println("[beforeSave] " + post);

        JpaSpecificationBuilder<Post> query = JpaSpecificationBuilder.of(Post.class);
        query.where()
            .and().eq("id", post.getPostId()).build();
    }

    @HandleBeforeDelete
    public void beforeDelete(Post post) {
        System.out.println("[beforeDelete] " + post);

        JpaSpecificationBuilder<Post> query = JpaSpecificationBuilder.of(Post.class);
        query.where()
            .and().eq("id", post.getPostId()).build();
    }
}