package com.esd.academicerp.controller;

import com.esd.academicerp.dto.StudentAdmissionRequest;
import com.esd.academicerp.dto.StudentResponse;
import com.esd.academicerp.security.CurrentUser;
import com.esd.academicerp.security.Role;
import com.esd.academicerp.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    /** Use case 1.1 - admit a student (form fields + photograph as multipart/form-data). */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> admitStudent(@Valid @ModelAttribute StudentAdmissionRequest request) {
        StudentResponse created = studentService.admitStudent(request);
        return ResponseEntity.created(URI.create("/api/students/" + created.studentId())).body(created);
    }

    /** All admitted students (newest first). */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentResponse> getAllStudents() {
        return studentService.getAllStudents();
    }

    /** The logged-in student's own profile (Normal User). */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public StudentResponse getMyProfile(Authentication authentication) {
        return studentService.getStudentByEmail(CurrentUser.email(authentication));
    }

    /** One student - admin: anyone; normal user: only themself. */
    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public StudentResponse getStudent(@PathVariable Integer studentId, Authentication authentication) {
        return studentService.getStudent(studentId, CurrentUser.email(authentication),
                CurrentUser.hasRole(authentication, Role.ADMIN));
    }

    /** The photograph file, streamed from disk. */
    @GetMapping("/{studentId}/photo")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Resource> getPhoto(@PathVariable Integer studentId, Authentication authentication) {
        StudentService.PhotoFile photo = studentService.getPhoto(studentId, CurrentUser.email(authentication),
                CurrentUser.hasRole(authentication, Role.ADMIN));
        return ResponseEntity.ok()
                .contentType(photo.mediaType())
                .cacheControl(CacheControl.noCache().cachePrivate())
                .body(photo.resource());
    }
}
