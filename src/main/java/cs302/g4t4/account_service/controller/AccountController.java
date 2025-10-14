package cs302.g4t4.account_service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import cs302.g4t4.account_service.client.UserClient;
import cs302.g4t4.account_service.client.AuthenticationAndAuthorizationClient;
import cs302.g4t4.account_service.dto.User;

@RestController
@RequestMapping("/account")
public class AccountController {

    @Autowired
    private UserClient userClient;

    @Autowired
    private AuthenticationAndAuthorizationClient authClient;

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
