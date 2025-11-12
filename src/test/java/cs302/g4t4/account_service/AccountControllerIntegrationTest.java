package cs302.g4t4.account_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.startsWith;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "COGNITO_USER_POOL_CLIENT_ID=${COGNITO_USER_POOL_CLIENT_ID:test-client-id}",
    "COGNITO_CLIENT_SECRET=${COGNITO_CLIENT_SECRET:test-secret}",
    "COGNITO_USER_POOL_DOMAIN=${COGNITO_USER_POOL_DOMAIN:https://test.auth.us-east-1.amazoncognito.com}",
    "FRONTEND_URL=${FRONTEND_URL:http://localhost/}",
    "ACCOUNT_SERVICE_URL=${ACCOUNT_SERVICE_URL:http://localhost:8080}"
})
class AccountControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthCheckShouldReturnOk() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("account-service"))
                .andExpect(jsonPath("$.message").value("Service is healthy."));
    }

    @Test
    void sessionWithoutAuthShouldReturn401() throws Exception {
        mockMvc.perform(get("/session"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sessionWithOAuthShouldReturn200() throws Exception {
        mockMvc.perform(get("/session").with(oauth2Login()
                .attributes(attrs -> {
                    attrs.put("email", "test@example.com");
                    attrs.put("name", "Test User");
                })))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value("user"))
                .andExpect(jsonPath("$.user.email").value("test@example.com"))
                .andExpect(jsonPath("$.user.name").value("Test User"));
    }

    @Test
    void loginShouldRedirectToCognito() throws Exception {
        mockMvc.perform(get("/userLogin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().exists("Location"));
    }

    @Test
    void logoutShouldRedirectToCognito() throws Exception {
        mockMvc.perform(get("/userLogout").with(oauth2Login()))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", startsWith("https://test.auth.us-east-1.amazoncognito.com")));
    }
}
