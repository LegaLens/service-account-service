package cs302.g4t4.account_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import cs302.g4t4.account_service.dto.User;

@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserClient {
    @GetMapping("/health")
    String healthCheck();
	@PostMapping("/users")
	User createUser(@RequestBody User user);
    @PostMapping("/users/login")
    User getUserByUsernameOrEmailAndPassword(@RequestBody User user);
}