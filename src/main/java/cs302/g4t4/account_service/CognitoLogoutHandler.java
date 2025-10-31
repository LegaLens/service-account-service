package cs302.g4t4.account_service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SimpleUrlLogoutSuccessHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;

/**
 * Cognito has a custom logout url.
 * See more information <a href="https://docs.aws.amazon.com/cognito/latest/developerguide/logout-endpoint.html">here</a>.
 */
@Component
public class CognitoLogoutHandler extends SimpleUrlLogoutSuccessHandler implements Cloneable {

    /**
     * The domain of your user pool. Injected from environment as COGNITO_USER_POOL_DOMAIN.
     */
    @Value("${cognito.domain}")
    protected String domain;

    /**
     * An allowed callback URL. Injected from environment as COGNITO_LOGOUT_URI.
     */
    @Value("${cognito.logout-uri}")
    protected String logoutRedirectUrl;

    /**
     * The ID of your User Pool Client. Injected from environment as COGNITO_USER_POOL_CLIENT_ID.
     */
    @Value("${spring.security.oauth2.client.registration.cognito.client-id}")
    protected String userPoolClientId;

    public CognitoLogoutHandler(CognitoLogoutHandler original) {
        this.domain = original.domain;
        this.logoutRedirectUrl = original.logoutRedirectUrl;
        this.userPoolClientId = original.userPoolClientId;
    }

    /**
     * Here, we must implement the new logout URL request. We define what URL to send our request to, and set out client_id and logout_uri parameters.
     */
    @Override
    protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        return UriComponentsBuilder
                .fromUri(URI.create(domain + "/logout"))
                .queryParam("client_id", userPoolClientId)
                .queryParam("logout_uri", logoutRedirectUrl)
                .encode(StandardCharsets.UTF_8)
                .build()
                .toUriString();
    }

    /**
     * Creates a clone of this CognitoLogoutHandler.
     * @return a cloned instance of CognitoLogoutHandler
     */
    @Override
    public CognitoLogoutHandler clone() {
        try {
            return (CognitoLogoutHandler) super.clone();
        } catch (CloneNotSupportedException e) {
            return new CognitoLogoutHandler(this);
        }
    }
}
