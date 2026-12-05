package com.esd.academicerp.dto;

import java.math.BigDecimal;

/** Student data returned to the frontend. The photograph is exposed as a URL, never as bytes in JSON. */
public record StudentResponse(
        Integer studentId,
        String rollNumber,
        String firstName,
        String lastName,
        String email,
        String photographUrl,
        BigDecimal cgpa,
        Integer totalCredits,
        Integer graduationYear,
        Integer domainId,
        String domainProgram,
        Integer batch,
        String specialisation
) {
}
