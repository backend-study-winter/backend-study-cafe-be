package com.backendstudywinter.studycafe.post;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PostService {

    private static final String TEST_MEMBER_EMAIL =
            "week1-author@example.test";

    private static final DateTimeFormatter UTC_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    private final JdbcClient jdbcClient;

    public PostService(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }


    @Transactional
    public int create(String title, String content) {
        String trimmedTitle = title == null ? "" : title.trim();
        String trimmedContent = content == null ? "" : content.trim();

        validate(trimmedTitle, trimmedContent);

        Integer authorId = findTestMemberId();

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql("""
                        INSERT INTO assignment_posts (author_id, title, content)
                        VALUES (:authorId, :title, :content)
                        """)
                .param("authorId", authorId)
                .param("title", trimmedTitle)
                .param("content", trimmedContent)
                .update(keyHolder, "post_id");

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException("게시글 ID 생성에 실패했습니다.");
        }

        return key.intValue();
    }

    public PostPage getPosts(int page, int size) {
        validatePage(page, size);

        long totalElements = jdbcClient.sql("""
                        SELECT COUNT(*)
                        FROM assignment_posts
                        """)
                .query(Long.class)
                .single();

        List<PostListItem> items = jdbcClient.sql("""
                        SELECT
                            p.post_id,
                            p.title,
                            p.author_id,
                            m.nickname,
                            m.withdrawn_at,
                            p.created_at
                        FROM assignment_posts p
                        JOIN members m ON m.member_id = p.author_id
                        ORDER BY p.created_at DESC, p.post_id DESC
                        LIMIT :size OFFSET :offset
                        """)
                .param("size", size)
                .param("offset", (long) page * size)
                .query((rs, rowNum) -> new PostListItem(
                        rs.getInt("post_id"),
                        rs.getString("title"),
                        new Author(
                                rs.getInt("author_id"),
                                getNickname(
                                        rs.getString("nickname"),
                                        rs.getObject("withdrawn_at") != null
                                ),
                                rs.getObject("withdrawn_at") != null
                        ),
                        0,
                        formatDateTime(rs.getObject("created_at", LocalDateTime.class))
                )).list();

        int totalPages = (int) Math.ceil(
                (double) totalElements / size
        );

        return new PostPage(items, page, size, totalElements, totalPages);
    }

    public PostDetail getPost(int postId) {
        Integer currentMemberId = findTestMemberId();

        return jdbcClient.sql("""
                SELECT
                    p.post_id,
                    p.title,
                    p.content,
                    p.author_id,
                    m.nickname,
                    m.withdrawn_at,
                    p.created_at,
                    p.updated_at
                FROM assignment_posts p
                JOIN members m ON m.member_id = p.author_id
                WHERE p.post_id = :postId
                """)
                .param("postId", postId)
                .query((rs, rowNum) -> {
                    boolean withdrawn =
                            rs.getObject("withdrawn_at") != null;

                    LocalDateTime updatedAt =
                            rs.getObject("updated_at", LocalDateTime.class);

                    int authorId = rs.getInt("author_id");

                    return new PostDetail(
                            rs.getInt("post_id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            new Author(
                                    authorId,
                                    getNickname(rs.getString("nickname"), withdrawn),
                                    withdrawn
                            ),
                            authorId == currentMemberId,
                            formatDateTime(rs.getObject("created_at", LocalDateTime.class)),
                            updatedAt == null
                                    ? null
                                    : formatDateTime(updatedAt),
                            0
                    );
                })
                .optional()
                .orElseThrow(() -> new PostNotFoundException());
    }
}




    private Integer findTestMemberId() {
        return jdbcClient.sql("""
                SELECT member_id
                FROM members
                WHERE email = :email
                  AND withdrawn_at IS NULL
                """)
                .param("email", TEST_MEMBER_EMAIL)
                .query(Integer.class)
                .optional()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "로컬 테스트 회원을 찾을 수 없습니다."
                        )
                );
    }

    private void validate(String title, String content) {
        if (title.length() < 2 || title.length() > 100) {
            throw new InvalidInputException("title", "제목은 앞뒤 공백을 제외하고 2~100자로 입력해주세요.");
        }

        if (content.length() < 1 || content.length() > 10000) {
            throw new InvalidInputException("content", "내용은 1~10,000자로 입력해주세요.");
        }
    }

    private void validatePage(int page, int size) {
        if (page < 0) {
            throw new InvalidInputException("page", "페이지는 0 이상이어야 합니다.");
        }

        if (size < 1 || size > 50) {
            throw new InvalidInputException("size", "페이지 크기는 1~50이어야 합니다.");
        }
    }

    private String getNickname(String nickname, boolean withdrawn) {
        return withdrawn ? "탈퇴한 회원" : nickname;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }

        return dateTime.atOffset(ZoneOffset.UTC)
                .format(UTC_FORMATTER);
    }

    public record Author(int memberId, String nickname, boolean withdrawn) {}

    public record PostListItem(int postId, String title, Author author, int commentCount, String createdAt) {}

    public record PostPage(List<PostListItem> items, int page, int size, long totalElements, int totalPages) {}

    public record PostDetail(int postId, String title, String content, Author author, boolean mine, String createdAt, String updatedAt, int commentCount) {}

    public static class InvalidInputException extends RuntimeException {
        private final String field;
        private final String reason;

        public InvalidInputException(String field, String reason) {
            super(reason);
            this.field = field;
            this.reason = reason;
        }

        public String getField() {
            return field;
        }

        public String getReason() {
            return reason;
        }
    }

    public static class PostNotFoundException extends RuntimeException {}
}
