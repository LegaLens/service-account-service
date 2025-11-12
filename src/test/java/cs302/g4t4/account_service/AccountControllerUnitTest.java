package cs302.g4t4.account_service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerUnitTest {

    @Test
    void session_WithAuthenticatedOAuth2User_ShouldReturnUserInfo() throws Exception {
        // Create controller instance using reflection to avoid Spring dependency issues
        AccountController accountController = createControllerInstance();
        
        // Mock Authentication and OAuth2User
        OAuth2AuthenticationToken authentication = mock(OAuth2AuthenticationToken.class);
        OAuth2User oauth2User = mock(OAuth2User.class);

        // Create attributes map
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("sub", "user123");
        attributes.put("email", "test@example.com");
        attributes.put("name", "Test User");

        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getPrincipal()).thenReturn(oauth2User);
        when(oauth2User.getAttributes()).thenReturn(attributes);

        // Call the method directly
        ResponseEntity<?> response = accountController.getSession(authentication);

        // Assert the response
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) response.getBody();
        assertThat(result).isNotNull();
        assertThat(result.get("user")).isInstanceOf(Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> user = (Map<String, Object>) result.get("user");
        assertThat(user.get("id")).isEqualTo("user123");
        assertThat(user.get("email")).isEqualTo("test@example.com");
        assertThat(user.get("name")).isEqualTo("Test User");
    }

    @Test
    void session_WithUnauthenticatedUser_ShouldThrowUnauthorized() throws Exception {
        AccountController accountController = createControllerInstance();
        
        OAuth2AuthenticationToken authentication = mock(OAuth2AuthenticationToken.class);
        doReturn(false).when(authentication).isAuthenticated();

        assertThatThrownBy(() -> accountController.getSession(authentication))
            .isInstanceOf(ResponseStatusException.class)
            .extracting("status")
            .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void session_WithNullAuthentication_ShouldThrowUnauthorized() throws Exception {
        AccountController accountController = createControllerInstance();
        
        assertThatThrownBy(() -> accountController.getSession(null))
            .isInstanceOf(ResponseStatusException.class)
            .extracting("status")
            .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private AccountController createControllerInstance() throws Exception {
        // Use reflection to create instance without Spring dependencies
        Class<?> clazz = Class.forName("cs302.g4t4.account_service.AccountController");
        return (AccountController) clazz.getDeclaredConstructor().newInstance();
    }

    // Add more unit tests for other methods, mocking dependencies as needed
}