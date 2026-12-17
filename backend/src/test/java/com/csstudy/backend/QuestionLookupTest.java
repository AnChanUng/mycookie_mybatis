package com.csstudy.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 문제와 분류 조회: 있는 것은 그대로 내려 주고, 없는 번호나 주소는 404와 안내 문구로 답한다
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuestionLookupTest {

    @Autowired MockMvc mvc;

    @Test
    void listsCategoriesAndQuestions() throws Exception {
        mvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").exists());
        mvc.perform(get("/api/v1/questions/category/database"))
                .andExpect(status().isOk());
    }

    @Test
    void unknownQuestionIsNotFound() throws Exception {
        mvc.perform(get("/api/v1/questions/987654321"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("QUESTION_NOT_FOUND"))
                .andExpect(jsonPath("$.error").value("찾는 문제가 없어요. 주소를 다시 확인해 주세요."));
    }

    @Test
    void unknownCategoryIsNotFound() throws Exception {
        mvc.perform(get("/api/v1/categories/no-such-category"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CATEGORY_NOT_FOUND"));
    }
}
