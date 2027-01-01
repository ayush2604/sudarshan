package com.trafficinspector.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.trafficinspector.TestDatabaseConfig;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("Web")
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class CheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void bothRuleAndUserId() throws Exception {
         mockMvc.perform(post("/v1/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rule\":\"login\",\"userId\":\"AAAAA\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void noUserId() throws Exception {
         mockMvc.perform(post("/v1/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rule\":\"login\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.userId").exists());
    }

    @Test
    void emptyUserId() throws Exception {
         mockMvc.perform(post("/v1/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rule\":\"login\",\"userId\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.userId").exists());
    }

    @Test
    void noRule() throws Exception {
         mockMvc.perform(post("/v1/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":\"AAAAA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.rule").exists());
    }

    @Test
    void emptyRule() throws Exception {
         mockMvc.perform(post("/v1/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rule\":\"\",\"userId\":\"AAAAA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.rule").exists());
    }

    @Test
     void brokenJsonUsesTheSameErrorFormat() throws Exception {
          mockMvc.perform(post("/v1/check")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{oops"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.title").exists());
}
}
