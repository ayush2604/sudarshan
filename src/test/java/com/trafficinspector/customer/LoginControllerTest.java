package com.trafficinspector.customer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.trafficinspector.TestDatabaseConfig;

@Tag("Web")
@Transactional
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabaseConfig.class)
class LoginControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private CustomerService customerService;

    @Test
    void loginSuccessWithRightPassword() throws Exception{
        customerService.signUp(new CreateCustomerRequest("AAAAA", "aaaaa@example.com", "my-secret-1"));
        mockMvc.perform(post("/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"aaaaa@example.com\",\"password\":\"my-secret-1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.expiresAt").exists());
    }

    @Test
    void loginFailureWithWrongPassword() throws Exception{
        customerService.signUp(new CreateCustomerRequest("BBBBB", "bbbbb@example.com", "my-secret-1"));
        mockMvc.perform(post("/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"bbbbb@example.com\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email or password is wrong."));
    }

    @Test
    void loginFailureWithUnknownMail() throws Exception{
        mockMvc.perform(post("/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"ccccc@example.com\",\"password\":\"dummy-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Email or password is wrong."));
    }

    @Test
    void loginFailureWithEmptyPassword() throws Exception{
        customerService.signUp(new CreateCustomerRequest("DDDDD", "ddddd@example.com", "my-secret-1"));
        mockMvc.perform(post("/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"ddddd@example.com\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.password").exists());
    }
}
