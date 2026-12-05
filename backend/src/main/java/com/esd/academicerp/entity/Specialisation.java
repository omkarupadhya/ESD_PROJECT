package com.esd.academicerp.entity;

import jakarta.persistence.*;

/**
 * Maps table {@code specialisation}. A student's specialisation is computed
 * later (use case 5.2); at admission it is NULL.
 */
@Entity
@Table(name = "specialisation")
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Integer specialisationId;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "year")
    private Integer year;

    @Column(name = "credits_required")
    private Integer creditsRequired;

    public Specialisation() {
    }

    public Integer getSpecialisationId() { return specialisationId; }
    public void setSpecialisationId(Integer specialisationId) { this.specialisationId = specialisationId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Integer getCreditsRequired() { return creditsRequired; }
    public void setCreditsRequired(Integer creditsRequired) { this.creditsRequired = creditsRequired; }
}
