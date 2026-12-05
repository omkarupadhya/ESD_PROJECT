package com.esd.academicerp.dto;

import java.util.List;

/** The logged-in Google user and the application roles resolved for that e-mail. */
public record CurrentUserResponse(
        String email,
        String name,
        String pictureUrl,
        List<String> roles
) {
}
