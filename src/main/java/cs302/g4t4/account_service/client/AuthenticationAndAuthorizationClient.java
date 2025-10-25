package cs302.g4t4.account_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import cs302.g4t4.account_service.dto.User;
import java.util.Map;

@FeignClient(name = "auth-service", url = "${auth.service.url}")
public interface AuthenticationAndAuthorizationClient {
    @GetMapping("/auth/health")
    String healthCheck();

    @PostMapping("/auth/register")
    Map<String, Object> registerUser(@RequestBody User user);

    @PostMapping("/auth/login")
    Map<String, Object> loginUser(@RequestBody User user);
}