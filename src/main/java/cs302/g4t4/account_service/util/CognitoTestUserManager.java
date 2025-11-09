package cs302.g4t4.account_service.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.*;

/**
 * Utility class for managing test users in Cognito.
 * Use this in integration tests or test setup scripts.
 */
@Component
public class CognitoTestUserManager {

    @Value("${spring.security.oauth2.client.provider.cognito.issuer-uri}")
    private String issuerUri;

    @Value("${app.aws.region}")
    private String awsRegion;

    private String extractUserPoolId() {
        // Extract from issuer-uri: https://cognito-idp.REGION.amazonaws.com/POOL_ID
        String[] parts = issuerUri.split("/");
        return parts[parts.length - 1];
    }

    public void createTestUser(String email, String temporaryPassword) {
        try (CognitoIdentityProviderClient client = CognitoIdentityProviderClient.builder()
                .region(Region.of(awsRegion))
                .build()) {

            AdminCreateUserRequest request = AdminCreateUserRequest.builder()
                    .userPoolId(extractUserPoolId())
                    .username(email)
                    .temporaryPassword(temporaryPassword)
                    .userAttributes(
                            AttributeType.builder()
                                    .name("email")
                                    .value(email)
                                    .build(),
                            AttributeType.builder()
                                    .name("email_verified")
                                    .value("true")
                                    .build()
                    )
                    .messageAction(MessageActionType.SUPPRESS) // Don't send welcome email
                    .build();

            client.adminCreateUser(request);
        }
    }

    public void deleteTestUser(String email) {
        try (CognitoIdentityProviderClient client = CognitoIdentityProviderClient.builder()
                .region(Region.of(awsRegion))
                .build()) {

            AdminDeleteUserRequest request = AdminDeleteUserRequest.builder()
                    .userPoolId(extractUserPoolId())
                    .username(email)
                    .build();

            client.adminDeleteUser(request);
        }
    }

    public void setUserPassword(String email, String password) {
        try (CognitoIdentityProviderClient client = CognitoIdentityProviderClient.builder()
                .region(Region.of(awsRegion))
                .build()) {

            AdminSetUserPasswordRequest request = AdminSetUserPasswordRequest.builder()
                    .userPoolId(extractUserPoolId())
                    .username(email)
                    .password(password)
                    .permanent(true)
                    .build();

            client.adminSetUserPassword(request);
        }
    }
}
