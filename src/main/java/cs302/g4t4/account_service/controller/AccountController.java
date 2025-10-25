package cs302.g4t4.account_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import cs302.g4t4.account_service.client.UserClient;
import cs302.g4t4.account_service.client.AuthenticationAndAuthorizationClient;
import cs302.g4t4.account_service.dto.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private UserClient userClient;

    @Autowired
    private AuthenticationAndAuthorizationClient authClient;

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, String> statusMap = new HashMap<>();
        try {
            String userHealthJson = userClient.healthCheck();
            String authHealthJson = authClient.healthCheck();
            JsonNode userNode = mapper.readTree(userHealthJson);
            JsonNode authNode = mapper.readTree(authHealthJson);
            statusMap.put("userService", userNode.path("message").asText());
            statusMap.put("authService", authNode.path("message").asText());
            return ResponseEntity.ok(statusMap);
        } catch (Exception e) {
            statusMap.put("error", "Error fetching health messages: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(statusMap);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody User user) {
        // 3. Normalize token response for frontend
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. Create user in user-service
            User createdUser = userClient.createUser(user);

            // 2. Register user in auth-service (or Cognito)
            Map<String, Object> authResponse = authClient.registerUser(createdUser);

            if (authResponse.containsKey("token")) {
                // Local placeholder structure
                result.put("id_token", authResponse.get("token"));
            } else if (authResponse.containsKey("AuthenticationResult")) {
                // Cognito AdminInitiateAuth structure
                Map<String, Object> authResult = (Map<String, Object>) authResponse.get("AuthenticationResult");
                result.put("id_token", authResult.get("IdToken"));
                result.put("access_token", authResult.get("AccessToken"));
                result.put("refresh_token", authResult.get("RefreshToken"));
                result.put("token_type", authResult.get("TokenType"));
                result.put("expires_in", authResult.get("ExpiresIn"));
            } else if (authResponse.containsKey("id_token")) {
                // Cognito OAuth2 structure
                result.putAll(authResponse);
            }

            return ResponseEntity.ok(result);
        } catch (feign.FeignException.Conflict e) {
            // 409 Conflict → user already exists
            result.put("message", "User already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);

        } catch (feign.FeignException.BadRequest e) {
            // 400 Bad Request → invalid data
            result.put("message", "Invalid registration data");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);

        } catch (feign.FeignException e) {
            // Any other Feign exception (e.g., downstream 500)
            result.put("message", "Error contacting user or auth service: " + e.status());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);

        } catch (Exception e) {
            // Catch any other unexpected exceptions
            result.put("message", "Unexpected error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
        }
    }


    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody User user) {
        Map<String, Object> authResponse = authClient.loginUser(user);

        Map<String, Object> result = new HashMap<>();

        if (authResponse.containsKey("token")) {
            result.put("id_token", authResponse.get("token"));
        } else if (authResponse.containsKey("AuthenticationResult")) {
            Map<String, Object> authResult = (Map<String, Object>) authResponse.get("AuthenticationResult");
            result.put("id_token", authResult.get("IdToken"));
            result.put("access_token", authResult.get("AccessToken"));
            result.put("refresh_token", authResult.get("RefreshToken"));
            result.put("token_type", authResult.get("TokenType"));
            result.put("expires_in", authResult.get("ExpiresIn"));
        } else if (authResponse.containsKey("id_token")) {
            result.putAll(authResponse);
        }

        return ResponseEntity.ok(result);
    }

}
