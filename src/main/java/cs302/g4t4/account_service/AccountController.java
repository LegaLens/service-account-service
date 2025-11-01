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
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

import cs302.g4t4.account_service.amqp.MessagePublisher;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/account-service")
public class AccountController {

    private String mockJwtToken;

    @Value("${app.aws.region}")
    private String awsRegion;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    @Autowired
    private MessagePublisher messagePublisher;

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

    @RequestMapping(value = "/logout", method = RequestMethod.GET)
    public void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Redirect to Spring's /logout endpoint
        response.sendRedirect("/logout");
    }

    @RequestMapping(value = "/login", method = RequestMethod.GET)
    public void login(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // Forward the request internally to Spring’s /login endpoint
        request.getRequestDispatcher("/oauth2/authorization/cognito").forward(request, response);
    }
    
    @RequestMapping(value = "/delete", method=RequestMethod.GET)
    public ResponseEntity<Void> deleteAccount(OAuth2AuthenticationToken authentication, HttpServletRequest request, HttpServletResponse response, @AuthenticationPrincipal Jwt jwt) {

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
            messagePublisher.publishAccountDeletedEvent(jwt.getClaimAsString("sub"));

            // Force logout by clearing security context and invalidating session
            SecurityContextHolder.clearContext();
            request.getSession().invalidate();

            // Redirect to homepage after successful deletion and logout
            return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, "/").build();

        } catch (CognitoIdentityProviderException e) {
            // Redirect to homepage on error as well
            return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, "/").build();
        }
    }

    @GetMapping("/jwt")
    public String getJwtToken(@AuthenticationPrincipal Jwt jwt) {
        if (jwt != null) {
            return jwt.getTokenValue();
        }
        return "No JWT token found";
    }
}
