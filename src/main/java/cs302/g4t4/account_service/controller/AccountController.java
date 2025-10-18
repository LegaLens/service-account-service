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
    public String register(@RequestBody User user) {
        // Create user in user service
        User createdUser = userClient.createUser(user);
        // Register user in auth service (optional, adjust as needed)
        String JWT_token = authClient.registerUser(createdUser);
        return JWT_token;
    }

    @PostMapping("/login")
    public String login(@RequestBody User user) {
        User foundUser = userClient.getUserByUsernameOrEmailAndPassword(user);
        String JWT_token = authClient.loginUser(foundUser);
        return JWT_token;
    }
}
