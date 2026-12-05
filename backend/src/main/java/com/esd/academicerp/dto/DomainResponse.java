package com.esd.academicerp.dto;

/** One entry of the domain drop-down, including how many seats are left. */
public record DomainResponse(
        Integer domainId,
        String program,
        Integer batch,
        Integer capacity,
        String qualification,
        long enrolled,
        long seatsAvailable
) {
}
