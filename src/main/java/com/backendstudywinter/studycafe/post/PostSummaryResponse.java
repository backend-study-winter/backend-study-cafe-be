package com.backendstudywinter.studycafe.post;

import java.time.Instant;

public record PostSummaryResponse(
        Integer postId,
        String title,
        AuthorResponse author,
        int commentCount,
        Instant createdAt
) {
    public static PostSummaryResponse from(AssignmentPost post){
        return new PostSummaryResponse(
                post.getId(),
                post.getTitle(),
                AuthorResponse.from(post.getAuthor()),
                0,
                post.getCreatedAt()
        );
    }

}
