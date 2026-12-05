package com.esd.academicerp.dto;

/** Roll number the next student of a domain would get (final number is assigned on submit). */
public record RollNumberPreviewResponse(Integer domainId, String nextRollNumber) {
}
