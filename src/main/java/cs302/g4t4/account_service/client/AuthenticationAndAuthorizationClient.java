package cs302.g4t4.account_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import cs302.g4t4.account_service.dto.User;

@FeignClient(name = "auth-service", url = "${auth.service.url}")
public interface AuthenticationAndAuthorizationClient {
    @GetMapping("/health")
    String healthCheck();
    @PostMapping("/register")
    String registerUser(@RequestBody User user);
    @PostMapping("/login")
    String loginUser(@RequestBody User user);
}
