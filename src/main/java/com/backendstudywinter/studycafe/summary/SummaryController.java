
package com.backendstudywinter.studycafe.summary;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {

    private final JdbcClient jdbcClient;

    public SummaryController(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @GetMapping
    public Summary getSummary() {
        long activeMemberCount = jdbcClient.sql("""
                SELECT COUNT(*)
                FROM members
                WHERE withdrawn_at IS NULL
                """)
                .query(Long.class)
                .single();

        long postCount = jdbcClient.sql("""
                SELECT COUNT(*)
                FROM assignment_posts
                """)
                .query(Long.class)
                .single();

        return new Summary(activeMemberCount, postCount);
    }

    public record Summary(long activeMemberCount, long postCount) {}
}
