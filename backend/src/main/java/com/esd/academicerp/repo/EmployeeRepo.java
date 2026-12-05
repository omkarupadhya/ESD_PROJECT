package com.esd.academicerp.repo;

import com.esd.academicerp.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepo extends JpaRepository<Employee, Integer> {

    boolean existsByEmailIgnoreCase(String email);

    /** True if the e-mail belongs to an employee of the given department (e.g. "Admin"). */
    boolean existsByEmailIgnoreCaseAndDepartment_NameIgnoreCase(String email, String departmentName);
}
