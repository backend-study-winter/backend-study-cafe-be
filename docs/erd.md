# ERD

> 기준은 [노션 기획서](https://app.notion.com/p/41497daea4da8054bda0d205817cb17d)다. [기능 명세](feature-spec.md)와 [API 명세](api-spec.md)를 함께 참고한다.

댓글 테이블 제약

`comments.post_id`는 필수다. 최상위 댓글은 `parent_comment_id`를 `NULL`로 두고, 답글은 같은 과제의 댓글만 부모로 참조한다. 미삭제 댓글은 본문이 있어야 하고, 삭제된 댓글은 본문을 비운다.

```sql
ALTER TABLE comments
    ADD CONSTRAINT uq_comments_post_comment UNIQUE (post_id, comment_id),
    ADD CONSTRAINT fk_comments_parent_same_post
        FOREIGN KEY (post_id, parent_comment_id)
        REFERENCES comments (post_id, comment_id),
    ADD CONSTRAINT chk_comments_deleted_content
        CHECK ((deleted_at IS NULL) = (content IS NOT NULL));
```

답글 작성과 부모 댓글 삭제

- 답글을 작성할 때는 트랜잭션 안에서 부모 댓글 행을 `SELECT … FOR UPDATE`로 잠근다. 요청한 과제의 최상위 댓글인지, `deleted_at`이 `NULL`인지 확인한 뒤 답글을 저장하고 커밋한다.
- 댓글을 삭제할 때는 같은 댓글 행을 잠근 뒤 `content = NULL`과 `deleted_at = 삭제 시각`을 한 번의 `UPDATE`로 반영한다. 부모 댓글 행과 기존 답글은 유지한다.
- 부모 삭제가 먼저 커밋되면 답글 작성을 거절한다. 답글 작성이 먼저 커밋되면 이후 부모를 삭제해도 작성된 답글은 유지한다.

## 다이어그램

```mermaid
erDiagram
    members ||..o{ assignmentPosts : writes
    members ||..o{ comments : writes
    assignmentPosts ||..o{ comments : has
    comments |o..o{ comments : parent_of

    members {
        INT member_id PK
        VARCHAR(255) google_subject UK "NULL 가능, Google sub, 정확히 일치하도록 비교"
        VARCHAR(30) name "NULL 가능, 탈퇴 시 비움"
        VARCHAR(20) nickname UK "NULL 가능, 탈퇴 시 비움"
        VARCHAR(100) email UK "NULL 가능, 탈퇴 시 비움"
        VARCHAR(50) interest "NULL 가능"
        VARCHAR(200) bio "NULL 가능"
        DATETIME created_at
        DATETIME updated_at
        DATETIME withdrawn_at "NULL이면 활동 중"
    }

    assignmentPosts["assignment_posts"] {
        INT post_id PK
        INT author_id FK
        VARCHAR(100) title
        TEXT content
        DATETIME created_at
        DATETIME updated_at "NULL 가능"
    }

    comments {
        INT comment_id PK
        INT post_id FK
        INT author_id FK
        INT parent_comment_id FK "NULL 가능, post_id와 복합 FK"
        VARCHAR(1000) content "NULL 가능, 삭제 시 비움"
        DATETIME created_at
        DATETIME updated_at "NULL 가능"
        DATETIME deleted_at "NULL이면 미삭제"
    }
```
