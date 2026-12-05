package com.esd.academicerp.service;

import com.esd.academicerp.dto.DomainResponse;
import com.esd.academicerp.dto.RollNumberPreviewResponse;
import com.esd.academicerp.entity.Domain;
import com.esd.academicerp.exception.ResourceNotFoundException;
import com.esd.academicerp.helper.RollNumberGenerator;
import com.esd.academicerp.mapper.DomainMapper;
import com.esd.academicerp.repo.DomainRepo;
import com.esd.academicerp.repo.StudentRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DomainService {

    private final DomainRepo domainRepo;
    private final StudentRepo studentRepo;
    private final DomainMapper domainMapper;
    private final RollNumberGenerator rollNumberGenerator;

    public DomainService(DomainRepo domainRepo, StudentRepo studentRepo, DomainMapper domainMapper,
                         RollNumberGenerator rollNumberGenerator) {
        this.domainRepo = domainRepo;
        this.studentRepo = studentRepo;
        this.domainMapper = domainMapper;
        this.rollNumberGenerator = rollNumberGenerator;
    }

    /** All domains for the drop-down, with seats left in each. */
    @Transactional(readOnly = true)
    public List<DomainResponse> getAllDomains() {
        Map<Integer, Long> enrolledByDomain = new HashMap<>();
        for (Object[] row : studentRepo.countStudentsPerDomain()) {
            enrolledByDomain.put((Integer) row[0], (Long) row[1]);
        }
        return domainRepo.findAllByOrderByBatchDescProgramAsc().stream()
                .map(d -> domainMapper.toResponse(d, enrolledByDomain.getOrDefault(d.getDomainId(), 0L)))
                .toList();
    }

    /** Shows the admin which roll number the next student would get (assigned for real on submit). */
    @Transactional(readOnly = true)
    public RollNumberPreviewResponse previewNextRollNumber(Integer domainId) {
        Domain domain = domainRepo.findById(domainId)
                .orElseThrow(() -> new ResourceNotFoundException("Domain with id " + domainId + " does not exist"));
        return new RollNumberPreviewResponse(domainId, rollNumberGenerator.nextRollNumber(domain));
    }
}
