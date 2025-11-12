package cs302.g4t4.account_service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "COGNITO_USER_POOL_CLIENT_ID=test-client-id",
    "COGNITO_CLIENT_SECRET=test-secret",
    "COGNITO_USER_POOL_DOMAIN=https://test.auth.us-east-1.amazoncognito.com",
    "COGNITO_LOGOUT_URI=http://localhost/"
})
class AccountServiceApplicationTests {

    @Test
    void contextLoads() {
        // Basic context load test
    }
}
