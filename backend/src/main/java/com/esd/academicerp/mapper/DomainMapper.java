package com.esd.academicerp.mapper;

import com.esd.academicerp.dto.DomainResponse;
import com.esd.academicerp.entity.Domain;
import org.springframework.stereotype.Component;

@Component
public class DomainMapper {

    public DomainResponse toResponse(Domain d, long enrolled) {
        long seatsAvailable = Math.max(0, d.getCapacity() - enrolled);
        return new DomainResponse(d.getDomainId(), d.getProgram(), d.getBatch(), d.getCapacity(),
                d.getQualification(), enrolled, seatsAvailable);
    }
}
