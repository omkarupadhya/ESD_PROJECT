package com.esd.academicerp.security;

import com.esd.academicerp.repo.EmployeeRepo;
import com.esd.academicerp.repo.StudentRepo;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Set;

/** Decides the roles of a Google account by looking its e-mail up in the database. */
@Component
public class RoleResolver {

    public static final String ADMIN_DEPARTMENT = "Admin";

    private final EmployeeRepo employeeRepo;
    private final StudentRepo studentRepo;

    public RoleResolver(EmployeeRepo employeeRepo, StudentRepo studentRepo) {
        this.employeeRepo = employeeRepo;
        this.studentRepo = studentRepo;
    }

    /** Empty set = the e-mail is not registered in the ERP, so login is refused. */
    @Transactional(readOnly = true)
    public Set<GrantedAuthority> resolve(String email) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        if (email == null || email.isBlank()) {
            return authorities;
        }
        if (employeeRepo.existsByEmailIgnoreCaseAndDepartment_NameIgnoreCase(email, ADMIN_DEPARTMENT)) {
            authorities.add(new SimpleGrantedAuthority(Role.ADMIN.authority()));
        }
        if (studentRepo.existsByEmailIgnoreCase(email)) {
            authorities.add(new SimpleGrantedAuthority(Role.USER.authority()));
        }
        return authorities;
    }
}
