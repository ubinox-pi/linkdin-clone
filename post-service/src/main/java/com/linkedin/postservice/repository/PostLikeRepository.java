package com.linkedin.postservice.repository;

import com.linkedin.postservice.entity.PostLikes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkdin.postservice.repository
 * Created by: Ashish Kushwaha on 13-06-2026 15:09
 * File: PostLikeRFRepository
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

@Repository
public interface PostLikeRepository extends JpaRepository<PostLikes, Long> {
    boolean existsByUserIdAndPostId(Long userId, Long postId);

    void deletePostLikesByUserIdAndPostId(Long userId, Long postId);
}
