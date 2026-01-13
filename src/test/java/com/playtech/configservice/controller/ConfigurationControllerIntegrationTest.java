package com.playtech.configservice.controller;

import com.playtech.configservice.repository.ConfigurationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ConfigurationControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConfigurationRepository configRepo;

    @BeforeEach
    void setUp() {
        configRepo.deleteAll();
    }

    @Test
    void shouldCreateAndRetrieveConfig() throws Exception {
        String configJson = """
            {
                "serviceName": "wallet-service",
                "key": "max_balance",
                "value": "1000",
                "active": true
            }
        """;

        mockMvc.perform(post("/api/configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(configJson))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id", notNullValue()));

        mockMvc.perform(get("/api/configs?serviceName=wallet-service"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].key", is("max_balance")));
    }

    @Test
    void shouldRejectInvalidConfig() throws Exception {
        String invalidJson = """
            {
                "serviceName": "", 
                "key": "valid_key",
                "value": "1000"
            }
        """;

        mockMvc.perform(post("/api/configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                        .andExpect(status().isBadRequest());
    }
}