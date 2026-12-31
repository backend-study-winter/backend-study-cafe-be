package com.backendstudywinter.studycafe.post;


import java.time.Instant;

public record PostDetailResponse(
        Integer postId,
        String title,
        String content,
        AuthorResponse author,
        boolean mine,
        Instant createdAt,
        Instant updatedAt,
        int commentCount


) {
    public static PostDetailResponse from(AssignmentPost post, boolean mine) {
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                AuthorResponse.from(post.getAuthor()),
                mine,
                post.getCreatedAt(),
                post.getUpdatedAt(),
                0
         );
    }
}
