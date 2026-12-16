CREATE TABLE IF NOT EXISTS members (
    member_id INT AUTO_INCREMENT PRIMARY KEY,
    google_subject VARCHAR(255) COLLATE utf8mb4_0900_bin,
    name VARCHAR(30),
    nickname VARCHAR(20),
    email VARCHAR(100),
    interest VARCHAR(50),
    bio VARCHAR(200),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    withdrawn_at DATETIME(6),
    CONSTRAINT uq_members_google_subject UNIQUE (google_subject),
    CONSTRAINT uq_members_nickname UNIQUE (nickname),
    CONSTRAINT uq_members_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS assignment_posts (
    post_id INT AUTO_INCREMENT PRIMARY KEY,
    author_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6),
    CONSTRAINT fk_assignment_posts_author FOREIGN KEY (author_id) REFERENCES members (member_id),
    INDEX idx_assignment_posts_created_at_post_id (created_at DESC, post_id DESC)
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS comments (
    comment_id INT AUTO_INCREMENT PRIMARY KEY,
    post_id INT NOT NULL,
    author_id INT NOT NULL,
    parent_comment_id INT,
    content VARCHAR(1000),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6),
    deleted_at DATETIME(6),
    CONSTRAINT uq_comments_post_comment UNIQUE (post_id, comment_id),
    CONSTRAINT fk_comments_post FOREIGN KEY (post_id) REFERENCES assignment_posts (post_id),
    CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES members (member_id),
    CONSTRAINT fk_comments_parent_same_post FOREIGN KEY (post_id, parent_comment_id)
        REFERENCES comments (post_id, comment_id),
    CONSTRAINT chk_comments_deleted_content CHECK ((deleted_at IS NULL) = (content IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARACTER SET utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO members (name, nickname, email)
VALUES ('로컬 테스트 회원 B', '1회차 테스트 회원 B', 'week1-author-b@example.test')
ON DUPLICATE KEY UPDATE member_id = members.member_id;
