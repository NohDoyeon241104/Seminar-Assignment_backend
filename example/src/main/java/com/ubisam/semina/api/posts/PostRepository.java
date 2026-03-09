package com.ubisam.semina.api.posts;

import com.ubisam.semina.domain.Post;
import io.u2ware.common.data.jpa.repository.RestfulJpaRepository;

public interface PostRepository extends RestfulJpaRepository<Post, Long> {

}