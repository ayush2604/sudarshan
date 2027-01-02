package com.trafficinspector.customer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.springframework.http.MediaType;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.trafficinspector.TestDatabaseConfig;

@Tag("Web")
@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void signUpReturnsCreatedCustomer() throws Exception{
        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"EEEEE\",\"email\":\"eeeee@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void takenEmailIsRefused() throws Exception{
        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"FFFFF\",\"email\":\"fffff@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.createdAt").exists());

        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"FFFFF\",\"email\":\"fffff@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidFieldsAreRefused() throws Exception{
        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"email\":\"invalidemail\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.email").exists())
                .andExpect(jsonPath("$.fields.password").exists());
    }

    @Test
    void passwordNotInReply() throws Exception{
        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"GGGGG\",\"email\":\"ggggg@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void emailShouldBeLowerCase() throws Exception{
        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"HHHHH\",\"email\":\"hhhhh@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.createdAt").exists());

        mockMvc.perform(post("/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"HHHHH\",\"email\":\"HHHHH@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isConflict());
    }
}
