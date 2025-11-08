package cs302.g4t4.account_service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

/**
 * Class to configure AWS Cognito as an OAuth 2.0 authorizer with Spring Security.
 * In this configuration, we specify our OAuth Client.
 * We also declare that all requests must come from an authenticated user.
 * Finally, we configure our logout handler.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Value("${app.login-success-redirect}")
    private String cognitoLoginUri;

    @Value("${FRONTEND_URL}")
    private String frontendUrl;

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "CognitoLogoutHandler is immutable and safe to store directly. Trying to solve this creates circular dependency issues when injecting application context.")
    private final CognitoLogoutHandler cognitoLogoutHandler;

    // Spring injects the bean here
    public SecurityConfiguration(CognitoLogoutHandler cognitoLogoutHandler) {
        this.cognitoLogoutHandler = cognitoLogoutHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        // Add CORS configuration FIRST
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        .csrf(csrf -> csrf.ignoringRequestMatchers(
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/userLogout")))
        .authorizeHttpRequests(authz -> authz
            // Allow OPTIONS requests for CORS preflight
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            // allow unauthenticated access to health, and the oauth2 endpoints
            .requestMatchers("/", "/health", "/userLogin").permitAll()
            .anyRequest().authenticated())
        .exceptionHandling(ex -> ex
            .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .formLogin(form -> form.disable())
        .oauth2Login(oauth2 -> oauth2
            .successHandler((request, response, authentication) -> {
                // On successful authentication, redirect to the configured URI
                response.sendRedirect(cognitoLoginUri);
            }))
        .logout(logout -> logout
            .logoutRequestMatcher(
                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/userLogout"))
            .logoutSuccessHandler(cognitoLogoutHandler)
        );

    return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(frontendUrl));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
