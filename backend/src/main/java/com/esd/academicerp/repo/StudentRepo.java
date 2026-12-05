package com.esd.academicerp.repo;

import com.esd.academicerp.entity.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepo extends JpaRepository<Student, Integer> {

    boolean existsByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"domain", "specialisation"})
    Optional<Student> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"domain", "specialisation"})
    Optional<Student> findWithDomainByStudentId(Integer studentId);

    @EntityGraph(attributePaths = {"domain", "specialisation"})
    List<Student> findAllByOrderByStudentIdDesc();

    long countByDomain_DomainId(Integer domainId);

    /** All roll numbers that start with a prefix such as "IMT2024". */
    @Query("select s.rollNumber from Student s where s.rollNumber like concat(:prefix, '%')")
    List<String> findRollNumbersStartingWith(@Param("prefix") String prefix);

    /** Number of admitted students per domain: rows of [domainId, count]. */
    @Query("select s.domain.domainId, count(s) from Student s group by s.domain.domainId")
    List<Object[]> countStudentsPerDomain();
}
