package com.esd.academicerp.config;

import com.esd.academicerp.dto.ApiError;
import com.esd.academicerp.security.CustomOidcUserService;
import com.esd.academicerp.security.SpaCsrfTokenRequestHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Security configuration:
 * <ul>
 *   <li>Google OAuth2 / OpenID Connect login (session based).</li>
 *   <li>RBAC: roles come from {@link CustomOidcUserService}; endpoints are guarded with @PreAuthorize.</li>
 *   <li>API errors are JSON: 401 when not logged in, 403 when the role is not allowed.</li>
 *   <li>CSRF protection with a cookie the React app reads (XSRF-TOKEN).</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomOidcUserService oidcUserService;
    private final ObjectMapper objectMapper;
    private final String frontendUrl;

    public SecurityConfig(CustomOidcUserService oidcUserService, ObjectMapper objectMapper,
                          @Value("${app.frontend-url}") String frontendUrl) {
        this.oidcUserService = oidcUserService;
        this.objectMapper = objectMapper;
        this.frontendUrl = frontendUrl;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler()))

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/oauth2/**", "/login/oauth2/**", "/error").permitAll()
                // URL-level RBAC (controllers repeat it with @PreAuthorize - defence in depth)
                .requestMatchers(HttpMethod.POST, "/api/students").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/students").hasRole("ADMIN")
                .requestMatchers("/api/domains/**").hasRole("ADMIN")
                .requestMatchers("/api/students/me").hasRole("USER")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())

            .oauth2Login(oauth -> oauth
                .userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService))
                // After a successful Google login go back to the React app.
                .successHandler((request, response, authentication) ->
                        response.sendRedirect(frontendUrl + "/"))
                // e.g. e-mail not registered -> React login page shows the reason.
                .failureHandler((request, response, exception) -> {
                    String code = (exception instanceof OAuth2AuthenticationException oae)
                            ? oae.getError().getErrorCode() : "login_failed";
                    response.sendRedirect(frontendUrl + "/login?error=" + URLEncoder.encode(code, StandardCharsets.UTF_8));
                }))

            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((request, response, authentication) ->
                        response.setStatus(HttpStatus.OK.value())))

            .exceptionHandling(ex -> ex
                // Not logged in -> 401 JSON (the React app then shows the login page)
                .authenticationEntryPoint((request, response, authException) ->
                        writeError(request, response, HttpStatus.UNAUTHORIZED, "Please log in to continue"))
                // Logged in but not allowed (also covers a missing/invalid CSRF token) -> 403 JSON
                .accessDeniedHandler((request, response, accessDeniedException) ->
                        writeError(request, response, HttpStatus.FORBIDDEN, "You do not have permission to perform this action")));

        return http.build();
    }

    private void writeError(HttpServletRequest request, HttpServletResponse response, HttpStatus status,
                            String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ApiError body = ApiError.of(status.value(), status.getReasonPhrase(), message, request.getRequestURI());
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
