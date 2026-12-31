package com.backendstudywinter.studycafe.post;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Transactional
class PostCreateValidationTests {
    private static final String EMOJI = "👍🏽";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbc;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        jdbc.update("insert into members (email, nickname) values (?, ?)",
                "week1-author@example.test", "작성자");
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void acceptsMaximumVisibleLengths() throws Exception {
        submit(quoted(EMOJI.repeat(100)), quoted(EMOJI.repeat(10_000)))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsVisibleLengthsOutsideRange() throws Exception {
        submit(quoted(EMOJI), quoted(EMOJI))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));
        submit(quoted(EMOJI.repeat(101)), quoted(EMOJI.repeat(10_001)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"))
                .andExpect(jsonPath("$.errors[1].field").value("content"));
    }

    @Test
    void rejectsTitleBeyondStorageLimitEvenWithinVisibleLength() throws Exception {
        submit(quoted("a" + "\u0301".repeat(32_768) + "b"), quoted("내용"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].reason").value("제목이 저장 가능한 크기를 초과했습니다."));
    }

    @Test
    void acceptsNumericTextAndRejectsNullWithFieldError() throws Exception {
        submit(quoted("123"), quoted("456")).andExpect(status().isCreated());
        submit("null", quoted("내용"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "true", "[]", "{}"})
    void rejectsNonStringValuesInBothFields(String value) throws Exception {
        expectUnreadable(submit(value, quoted("내용")));
        expectUnreadable(submit(quoted("제목"), value));
    }

    @Test
    void preservesErrorContractForMalformedJson() throws Exception {
        expectUnreadable(mvc.perform(post("/api/posts").contentType(MediaType.APPLICATION_JSON).content("{")));
    }

    private ResultActions submit(String title, String content) throws Exception {
        return mvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":" + title + ",\"content\":" + content + "}"));
    }

    private static void expectUnreadable(ResultActions result) throws Exception {
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors[0].field").value("body"));
    }

    private static String quoted(String text) {
        return "\"" + text + "\"";
    }
}
