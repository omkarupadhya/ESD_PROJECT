package com.esd.academicerp.controller;

import com.esd.academicerp.dto.CurrentUserResponse;
import com.esd.academicerp.security.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login itself is handled by Spring Security:
 *   GET  /oauth2/authorization/google  -> redirect to Google
 *   GET  /login/oauth2/code/google     -> Google redirects back here
 *   POST /api/auth/logout              -> logout
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** Who is logged in, and with which roles. 401 if nobody is logged in. */
    @GetMapping("/me")
    public CurrentUserResponse me(Authentication authentication) {
        String name = null;
        String picture = null;
        if (authentication.getPrincipal() instanceof OidcUser oidcUser) {
            name = oidcUser.getFullName();
            picture = oidcUser.getPicture();
        }
        return new CurrentUserResponse(CurrentUser.email(authentication), name, picture,
                CurrentUser.roles(authentication));
    }
}
