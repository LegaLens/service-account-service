package cs302.g4t4.account_service;

import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.DeleteUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.CognitoIdentityProviderException;
import software.amazon.awssdk.regions.Region;


@RestController
public class AccountController {

    @Value("${app.aws.region}")
    private String awsRegion;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    @RequestMapping(value = "/health", method = RequestMethod.GET)
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        try {
            InetAddress inetAddress = InetAddress.getLocalHost();
            String localIp = inetAddress.getHostAddress();

            response.put("message", "Service is healthy.");
            response.put("service", "account-service");
            response.put("ip_address", localIp);
            return ResponseEntity.ok(response);
        } catch (UnknownHostException e) {
            response.put("message", "Service is healthy but unable to get IP.");
            response.put("service", "account-service");
            response.put("ip_address", "unknown");
            return ResponseEntity.ok(response);
        }
    }

    @RequestMapping(value = "/userLogin", method = RequestMethod.GET)
    public void login(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println("[AccountController] Login endpoint called");
        // Redirect the client to start the OAuth2 authorization flow consistently.
        // Using a client-side redirect avoids timing/race issues caused by internal forwards.
        response.sendRedirect("/account-service/oauth2/authorization/cognito");
    }
    
    @RequestMapping(value = "/userDelete", method=RequestMethod.GET)
    public ResponseEntity<Void> deleteAccount(OAuth2AuthenticationToken authentication, HttpServletRequest request, HttpServletResponse response) {

        try (CognitoIdentityProviderClient cognitoClient = CognitoIdentityProviderClient.builder()
                .region(Region.of(awsRegion))
                .build()) {
            
            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName());
                        
            DeleteUserRequest deleteRequest = DeleteUserRequest.builder()
                    .accessToken(client.getAccessToken().getTokenValue())
                    .build();

            cognitoClient.deleteUser(deleteRequest);

            // Publish account deleted event
            // messagePublisher.publishAccountDeletedEvent((String) authentication.getPrincipal().getAttributes().get("sub"));

            // Force logout by clearing security context and invalidating session
            SecurityContextHolder.clearContext();
            request.getSession().invalidate();

            // Return success response
            return ResponseEntity.ok().build();

        } catch (CognitoIdentityProviderException e) {
            // Return bad request with Cognito error details
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header("X-Error-Message", "Cognito error: " + e.getMessage())
                .build();
        } catch (Exception e) {
            // Return bad request for other errors
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .header("X-Error-Message", "Account deletion failed: " + e.getMessage())
                .build();
        }
    }

    @RequestMapping(value = "/session", method = RequestMethod.GET)
    public ResponseEntity<?> getSession(OAuth2AuthenticationToken authentication) {
        // Note: Authentication is handled by SecurityConfiguration at the filter level.
        // This method assumes authentication is valid and focuses on extracting user info.
        // Integration tests verify the authentication boundary, unit tests focus on business logic.

        // Spring populates authentication with Cognito user info
        Map<String, Object> attributes = authentication.getPrincipal().getAttributes();
        Map<String, Object> user = new HashMap<>();
        user.put("id", attributes.get("sub"));
        user.put("email", attributes.get("email"));
        user.put("name", attributes.getOrDefault("name", authentication.getName()));

        return ResponseEntity.ok(Map.of("user", user));
    }
}
