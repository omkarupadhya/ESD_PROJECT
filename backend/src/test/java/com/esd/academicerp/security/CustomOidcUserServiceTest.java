package com.esd.academicerp.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomOidcUserServiceTest {

    private final RoleResolver roleResolver = mock(RoleResolver.class);
    private final CustomOidcUserService service = new CustomOidcUserService(roleResolver);

    @Test
    void registeredAdminGetsAdminRole() {
        when(roleResolver.resolve("admin@gmail.com"))
                .thenReturn(Set.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        OidcUser result = service.withApplicationRoles(googleUser("admin@gmail.com", true));

        assertEquals("admin@gmail.com", result.getName());
        assertTrue(result.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList().contains("ROLE_ADMIN"));
    }

    @Test
    void unregisteredEmailIsRejected() {
        when(roleResolver.resolve("stranger@gmail.com")).thenReturn(Set.of());

        OAuth2AuthenticationException ex = assertThrows(OAuth2AuthenticationException.class,
                () -> service.withApplicationRoles(googleUser("stranger@gmail.com", true)));
        assertEquals(CustomOidcUserService.ERROR_NOT_REGISTERED, ex.getError().getErrorCode());
    }

    @Test
    void unverifiedEmailIsRejected() {
        OAuth2AuthenticationException ex = assertThrows(OAuth2AuthenticationException.class,
                () -> service.withApplicationRoles(googleUser("x@gmail.com", false)));
        assertEquals(CustomOidcUserService.ERROR_EMAIL_NOT_VERIFIED, ex.getError().getErrorCode());
    }

    private static OidcUser googleUser(String email, boolean verified) {
        OidcIdToken token = OidcIdToken.withTokenValue("token")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .subject("google-sub-1")
                .claim("email", email)
                .claim("email_verified", verified)
                .build();
        return new DefaultOidcUser(List.of(new SimpleGrantedAuthority("OIDC_USER")), token);
    }
}
