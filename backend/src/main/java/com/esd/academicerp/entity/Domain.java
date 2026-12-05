package com.esd.academicerp.entity;

import jakarta.persistence.*;

/**
 * Maps table {@code domains}: a program offered for one batch,
 * e.g. program = "iMTech CSE", batch = 2024, capacity = 120.
 */
@Entity
@Table(name = "domains",
        uniqueConstraints = @UniqueConstraint(name = "uk_domains_program_batch", columnNames = {"program", "batch"}))
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Integer domainId;

    @Column(name = "program", nullable = false, length = 50)
    private String program;

    /** Admission year of the batch, e.g. 2024. Used in the roll number. */
    @Column(name = "batch", nullable = false)
    private Integer batch;

    /** Maximum number of students that can be admitted to this domain. */
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification")
    private String qualification;

    public Domain() {
    }

    public Domain(String program, Integer batch, Integer capacity, String qualification) {
        this.program = program;
        this.batch = batch;
        this.capacity = capacity;
        this.qualification = qualification;
    }

    public Integer getDomainId() { return domainId; }
    public void setDomainId(Integer domainId) { this.domainId = domainId; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public Integer getBatch() { return batch; }
    public void setBatch(Integer batch) { this.batch = batch; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }
}
