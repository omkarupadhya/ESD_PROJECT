package com.esd.academicerp.controller;

import com.esd.academicerp.dto.DomainResponse;
import com.esd.academicerp.dto.RollNumberPreviewResponse;
import com.esd.academicerp.service.DomainService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@PreAuthorize("hasRole('ADMIN')")
public class DomainController {

    private final DomainService domainService;

    public DomainController(DomainService domainService) {
        this.domainService = domainService;
    }

    /** Values for the "Domain" drop-down of the admission form. */
    @GetMapping
    public List<DomainResponse> getAllDomains() {
        return domainService.getAllDomains();
    }

    /** Roll number the next admitted student of this domain would receive. */
    @GetMapping("/{domainId}/next-roll-number")
    public RollNumberPreviewResponse previewNextRollNumber(@PathVariable Integer domainId) {
        return domainService.previewNextRollNumber(domainId);
    }
}
