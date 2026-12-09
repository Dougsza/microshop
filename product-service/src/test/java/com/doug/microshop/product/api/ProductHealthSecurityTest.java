package com.doug.microshop.product.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "USER_SERVICE_USERNAME=test-user",
        "USER_SERVICE_PASSWORD=test-password"
})
class ProductHealthSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthWithoutCredentialsReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void healthWithConfiguredUserReturnsOk() throws Exception {
        mockMvc.perform(get("/actuator/health")
                        .with(httpBasic("test-user", "test-password")))
                .andExpect(status().isOk());
    }
}

