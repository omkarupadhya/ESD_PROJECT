package com.esd.academicerp.service;

import com.esd.academicerp.dto.StudentAdmissionRequest;
import com.esd.academicerp.dto.StudentResponse;
import com.esd.academicerp.entity.Domain;
import com.esd.academicerp.entity.Student;
import com.esd.academicerp.exception.DomainCapacityExceededException;
import com.esd.academicerp.exception.DuplicateResourceException;
import com.esd.academicerp.exception.ResourceNotFoundException;
import com.esd.academicerp.helper.PhotoStorageService;
import com.esd.academicerp.helper.ProgramType;
import com.esd.academicerp.helper.RollNumberGenerator;
import com.esd.academicerp.mapper.StudentMapper;
import com.esd.academicerp.repo.DomainRepo;
import com.esd.academicerp.repo.EmployeeRepo;
import com.esd.academicerp.repo.StudentRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

/** Business logic of use case 1.1 - Student Admission. */
@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepo studentRepo;
    private final DomainRepo domainRepo;
    private final EmployeeRepo employeeRepo;
    private final RollNumberGenerator rollNumberGenerator;
    private final PhotoStorageService photoStorage;
    private final StudentMapper studentMapper;

    public StudentService(StudentRepo studentRepo, DomainRepo domainRepo, EmployeeRepo employeeRepo,
                          RollNumberGenerator rollNumberGenerator, PhotoStorageService photoStorage,
                          StudentMapper studentMapper) {
        this.studentRepo = studentRepo;
        this.domainRepo = domainRepo;
        this.employeeRepo = employeeRepo;
        this.rollNumberGenerator = rollNumberGenerator;
        this.photoStorage = photoStorage;
        this.studentMapper = studentMapper;
    }

    /**
     * Admits a new student:
     * <ol>
     *   <li>validate e-mail uniqueness and the photograph,</li>
     *   <li>lock the domains of the batch (SELECT ... FOR UPDATE),</li>
     *   <li>check the domain still has a free seat,</li>
     *   <li>generate the roll number from the domain (e.g. IMT2024001),</li>
     *   <li>save the photograph to disk and only its path in the DB.</li>
     * </ol>
     * READ_COMMITTED makes the count / last roll number reads see rows committed by an
     * admission that held the lock just before us.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public StudentResponse admitStudent(StudentAdmissionRequest request) {
        String email = StudentMapper.normaliseEmail(request.getEmail());

        if (studentRepo.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("A student with e-mail " + email + " is already registered");
        }
        if (employeeRepo.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("E-mail " + email + " belongs to an employee and cannot be used for a student");
        }
        photoStorage.validate(request.getPhoto());

        Domain domain = domainRepo.findById(request.getDomainId())
                .orElseThrow(() -> new ResourceNotFoundException("Domain with id " + request.getDomainId() + " does not exist"));
        ProgramType programType = ProgramType.fromProgram(domain.getProgram());

        // Serialise admissions of this batch (released automatically at commit / rollback).
        domainRepo.lockAllByBatch(domain.getBatch());

        long enrolled = studentRepo.countByDomain_DomainId(domain.getDomainId());
        if (enrolled >= domain.getCapacity()) {
            throw new DomainCapacityExceededException("No seats left in " + domain.getProgram() + " (" + domain.getBatch()
                    + "). Capacity " + domain.getCapacity() + " is full.");
        }

        String rollNumber = rollNumberGenerator.nextRollNumber(domain);
        int graduationYear = domain.getBatch() + programType.getDurationYears();

        String photoPath = photoStorage.store(request.getPhoto(), rollNumber);
        deletePhotoIfTransactionFails(photoPath);

        Student student = studentMapper.toEntity(request, domain, rollNumber, photoPath, graduationYear);
        studentRepo.saveAndFlush(student);

        log.info("Admitted student {} ({}) to {} {}", rollNumber, email, domain.getProgram(), domain.getBatch());
        return studentMapper.toResponse(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepo.findAllByOrderByStudentIdDesc().stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    /** Admin can see any student; a normal user can see only their own record. */
    @Transactional(readOnly = true)
    public StudentResponse getStudent(Integer studentId, String requesterEmail, boolean requesterIsAdmin) {
        Student student = findAndAuthorise(studentId, requesterEmail, requesterIsAdmin);
        return studentMapper.toResponse(student);
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentByEmail(String email) {
        Student student = studentRepo.findByEmailIgnoreCase(StudentMapper.normaliseEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("No student record exists for " + email));
        return studentMapper.toResponse(student);
    }

    @Transactional(readOnly = true)
    public PhotoFile getPhoto(Integer studentId, String requesterEmail, boolean requesterIsAdmin) {
        Student student = findAndAuthorise(studentId, requesterEmail, requesterIsAdmin);
        String path = student.getPhotographPath();
        Resource resource = photoStorage.load(path);
        return new PhotoFile(resource, photoStorage.mediaTypeOf(path));
    }

    /** Photo bytes + content type, returned to the controller. */
    public record PhotoFile(Resource resource, org.springframework.http.MediaType mediaType) {
    }

    private Student findAndAuthorise(Integer studentId, String requesterEmail, boolean requesterIsAdmin) {
        Student student = studentRepo.findWithDomainByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student with id " + studentId + " does not exist"));
        if (!requesterIsAdmin && !student.getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("Not allowed to view another student's record");
        }
        return student;
    }

    /** If the DB insert fails after the file was written, remove the orphan file. */
    private void deletePhotoIfTransactionFails(String photoPath) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != STATUS_COMMITTED) {
                        photoStorage.deleteQuietly(photoPath);
                    }
                }
            });
        }
    }
}
