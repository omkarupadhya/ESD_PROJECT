package com.esd.academicerp.mapper;

import com.esd.academicerp.dto.StudentAdmissionRequest;
import com.esd.academicerp.dto.StudentResponse;
import com.esd.academicerp.entity.Domain;
import com.esd.academicerp.entity.Student;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Converts between Student entity and DTOs. */
@Component
public class StudentMapper {

    public Student toEntity(StudentAdmissionRequest request, Domain domain, String rollNumber,
                            String photographPath, Integer graduationYear) {
        Student student = new Student();
        student.setRollNumber(rollNumber);
        student.setFirstName(request.getFirstName().trim());
        student.setLastName(blankToNull(request.getLastName()));
        student.setEmail(normaliseEmail(request.getEmail()));
        student.setPhotographPath(photographPath);
        student.setDomain(domain);
        student.setGraduationYear(graduationYear);
        student.setTotalCredits(0);
        student.setCgpa(null);            // no grades yet
        student.setSpecialisation(null);  // computed later (use case 5.2)
        student.setPlacementId(null);     // set later (use case 8.6)
        return student;
    }

    public StudentResponse toResponse(Student s) {
        Domain d = s.getDomain();
        return new StudentResponse(
                s.getStudentId(),
                s.getRollNumber(),
                s.getFirstName(),
                s.getLastName(),
                s.getEmail(),
                "/api/students/" + s.getStudentId() + "/photo",
                s.getCgpa(),
                s.getTotalCredits(),
                s.getGraduationYear(),
                d.getDomainId(),
                d.getProgram(),
                d.getBatch(),
                s.getSpecialisation() == null ? null : s.getSpecialisation().getName()
        );
    }

    public static String normaliseEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
