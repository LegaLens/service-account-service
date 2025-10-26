package cs302.g4t4.account_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.core.ParameterizedTypeReference;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "COGNITO_USER_POOL_CLIENT_ID=test-client-id",
    "COGNITO_CLIENT_SECRET=test-secret",
    "COGNITO_REDIRECT_URI=http://localhost/login/oauth2/code/cognito",
    "COGNITO_USER_POOL_DOMAIN=https://test.auth.us-east-1.amazoncognito.com",
    "COGNITO_LOGOUT_URI=http://localhost/logout",
    "AWS_REGION=us-east-1"
})
class AccountServiceApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void contextLoads() {
        // Basic context load test
    }

    @Test
    void testHealthEndpoint() {
        String url = "http://localhost:" + port + "/account-service/health";
        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<Map<String, Object>>() {});
        Map<String, Object> body = response.getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(body).containsKey("message");
        assertThat(body.get("service")).isEqualTo("account-service");
        assertThat(body).containsKey("ip_address");
    }

    // Note: For deleteAccount, logout, and login endpoints, they require authentication and AWS setup.
    // In a real scenario, you'd use @WithMockUser or mock AWS services.
    // For now, this tests the basic health endpoint integration.
}
