package com.backendstudywinter.studycafe;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration(proxyBeanMethods = false)
@Profile("local")
class LocalTestMemberConfiguration {

    private static final String TEST_MEMBER_EMAIL = "week1-author@example.test";

    @Bean
    ApplicationRunner prepareLocalTestMember(JdbcClient jdbcClient) {
        return args -> {
            jdbcClient.sql("""
                    INSERT INTO members (name, nickname, email)
                    VALUES (:name, :nickname, :email)
                    ON DUPLICATE KEY UPDATE member_id = members.member_id
                    """)
                    .param("name", "로컬 테스트 회원")
                    .param("nickname", "1회차 테스트 회원")
                    .param("email", TEST_MEMBER_EMAIL)
                    .update();

            boolean activeMemberExists = jdbcClient.sql("""
                    SELECT member_id FROM members WHERE email = :email AND withdrawn_at IS NULL
                    """)
                    .param("email", TEST_MEMBER_EMAIL)
                    .query(Integer.class)
                    .optional()
                    .isPresent();

            if (!activeMemberExists) {
                throw new IllegalStateException("로컬 테스트 회원을 준비할 수 없습니다. 회원의 닉네임과 이메일을 확인하세요.");
            }
        };
    }
}
