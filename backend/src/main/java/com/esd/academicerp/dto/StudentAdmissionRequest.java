package com.esd.academicerp.dto;

import jakarta.validation.constraints.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Form data sent by the admission page (multipart/form-data).
 * The photograph is validated by PhotoStorageService (type, size, real image content).
 */
public class StudentAdmissionRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be at most 50 characters")
    @Pattern(regexp = "^[\\p{L} .'-]+$", message = "First name may contain only letters, spaces, . ' and -")
    private String firstName;

    @Size(max = 50, message = "Last name must be at most 50 characters")
    @Pattern(regexp = "^[\\p{L} .'-]*$", message = "Last name may contain only letters, spaces, . ' and -")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Size(max = 100, message = "Email must be at most 100 characters")
    @Email(message = "Email is not valid")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Email is not valid")
    private String email;

    @NotNull(message = "Domain is required")
    @Positive(message = "Domain is not valid")
    private Integer domainId;

    private MultipartFile photo;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getDomainId() { return domainId; }
    public void setDomainId(Integer domainId) { this.domainId = domainId; }

    public MultipartFile getPhoto() { return photo; }
    public void setPhoto(MultipartFile photo) { this.photo = photo; }
}
