package com.esd.academicerp.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Runs right after Google has authenticated the user.
 * Replaces Google's default authorities with our application roles (ADMIN / USER)
 * and rejects accounts that are not registered in the ERP.
 */
@Service
public class CustomOidcUserService extends OidcUserService {

    public static final String ERROR_NOT_REGISTERED = "not_registered";
    public static final String ERROR_EMAIL_NOT_VERIFIED = "email_not_verified";

    private final RoleResolver roleResolver;

    public CustomOidcUserService(RoleResolver roleResolver) {
        this.roleResolver = roleResolver;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser googleUser = super.loadUser(userRequest);
        return withApplicationRoles(googleUser);
    }

    /** Separate method so it can be unit-tested without calling Google. */
    OidcUser withApplicationRoles(OidcUser googleUser) {
        String email = googleUser.getEmail();
        if (email == null || !Boolean.TRUE.equals(googleUser.getEmailVerified())) {
            throw new OAuth2AuthenticationException(new OAuth2Error(ERROR_EMAIL_NOT_VERIFIED),
                    "Google account e-mail is missing or not verified");
        }
        Set<GrantedAuthority> authorities = roleResolver.resolve(email);
        if (authorities.isEmpty()) {
            throw new OAuth2AuthenticationException(new OAuth2Error(ERROR_NOT_REGISTERED),
                    "E-mail " + email + " is not registered in Academic ERP");
        }
        // "email" is used as the principal name.
        return new DefaultOidcUser(authorities, googleUser.getIdToken(), googleUser.getUserInfo(), "email");
    }
}
