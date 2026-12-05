package com.esd.academicerp;

import com.esd.academicerp.dto.StudentAdmissionRequest;
import com.esd.academicerp.entity.Department;
import com.esd.academicerp.entity.Domain;
import com.esd.academicerp.entity.Employee;
import com.esd.academicerp.entity.Student;
import com.esd.academicerp.repo.DepartmentRepo;
import com.esd.academicerp.repo.DomainRepo;
import com.esd.academicerp.repo.EmployeeRepo;
import com.esd.academicerp.repo.StudentRepo;
import com.esd.academicerp.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end tests of use case 1.1 through the real HTTP layer, security and database (H2).
 * Covers the normal flow and the exception flows.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentAdmissionIntegrationTest {

    private static final String ADMIN_EMAIL = "admin.erp@gmail.com";

    @Autowired MockMvc mvc;
    @Autowired StudentRepo studentRepo;
    @Autowired DomainRepo domainRepo;
    @Autowired EmployeeRepo employeeRepo;
    @Autowired DepartmentRepo departmentRepo;
    @Autowired StudentService studentService;
    @Value("${app.upload-dir}") String uploadDir;

    Domain imtCse;
    Domain imtEce;
    Domain mtCse;
    Domain phd;

    @BeforeEach
    void setUp() {
        studentRepo.deleteAll();
        employeeRepo.deleteAll();
        domainRepo.deleteAll();
        departmentRepo.deleteAll();

        Department admin = departmentRepo.save(new Department("Admin", 10));
        Department accounts = departmentRepo.save(new Department("Accounts", 10));
        employeeRepo.save(new Employee("ERP", "Admin", ADMIN_EMAIL, "Officer", admin));
        employeeRepo.save(new Employee("Acc", "Staff", "accounts@gmail.com", "Clerk", accounts));

        imtCse = domainRepo.save(new Domain("iMTech CSE", 2024, 120, "12th PCM"));
        imtEce = domainRepo.save(new Domain("iMTech ECE", 2024, 60, "12th PCM"));
        mtCse = domainRepo.save(new Domain("MTech CSE", 2024, 150, "B.Tech + GATE"));
        phd = domainRepo.save(new Domain("PhD CSE", 2024, 1, "M.Tech"));
    }

    // ================================================================ normal flow

    @Test
    void adminAdmitsStudent_rollNumberGenerated_photoSavedOnDiskNotInDb() throws Exception {
        mvc.perform(admission("Asha", "Rao", "asha.rao@gmail.com", imtCse.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.rollNumber").value("IMT2024001"))
                .andExpect(jsonPath("$.email").value("asha.rao@gmail.com"))
                .andExpect(jsonPath("$.domainProgram").value("iMTech CSE"))
                .andExpect(jsonPath("$.graduationYear").value(2029))
                .andExpect(jsonPath("$.totalCredits").value(0));

        Student saved = studentRepo.findByEmailIgnoreCase("asha.rao@gmail.com").orElseThrow();
        assertThat(saved.getPhotographPath()).startsWith("students/imt2024001-").endsWith(".png");
        assertThat(Files.isRegularFile(Path.of(uploadDir).resolve(saved.getPhotographPath()))).isTrue();
    }

    @Test
    void sequenceIsSharedByPrefixAndBatch_andDifferentPrefixStartsAtOne() throws Exception {
        admitOk("A", "asha@gmail.com", imtCse, "IMT2024001");
        admitOk("B", "bala@gmail.com", imtEce, "IMT2024002");   // same IMT prefix -> continues
        admitOk("C", "chan@gmail.com", imtCse, "IMT2024003");
        admitOk("D", "deep@gmail.com", mtCse, "MT2024001");     // different prefix -> own sequence
    }

    @Test
    void emailIsStoredLowerCase() throws Exception {
        mvc.perform(admission("Ravi", "", "  Ravi.Kumar@Gmail.COM", imtCse.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest()); // leading spaces are rejected by validation
        mvc.perform(admission("Ravi", "", "Ravi.Kumar@Gmail.COM", imtCse.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ravi.kumar@gmail.com"))
                .andExpect(jsonPath("$.lastName").doesNotExist());
    }

    @Test
    void domainListShowsSeatsAndPreviewShowsNextRoll() throws Exception {
        admitOk("A", "asha@gmail.com", imtCse, "IMT2024001");
        mvc.perform(get("/api/domains").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
        mvc.perform(get("/api/domains/" + imtEce.getDomainId() + "/next-roll-number").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextRollNumber").value("IMT2024002"));
    }

    @Test
    void studentSeesOwnProfileAndPhoto_butNotOthers() throws Exception {
        admitOk("Asha", "asha@gmail.com", imtCse, "IMT2024001");
        admitOk("Bala", "bala@gmail.com", imtCse, "IMT2024002");
        Integer ashaId = studentRepo.findByEmailIgnoreCase("asha@gmail.com").orElseThrow().getStudentId();
        Integer balaId = studentRepo.findByEmailIgnoreCase("bala@gmail.com").orElseThrow().getStudentId();

        mvc.perform(get("/api/students/me").with(asStudent("asha@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber").value("IMT2024001"));
        mvc.perform(get("/api/students/" + ashaId + "/photo").with(asStudent("asha@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"));
        mvc.perform(get("/api/students/" + balaId).with(asStudent("asha@gmail.com")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/students/" + balaId + "/photo").with(asStudent("asha@gmail.com")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/students").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void currentUserEndpointReturnsRoles() throws Exception {
        mvc.perform(get("/api/auth/me").with(asAdmin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.roles[0]").value("ADMIN"));
    }

    // ================================================================ exception flows

    @Test
    void duplicateEmailIsRejectedWith409() throws Exception {
        admitOk("A", "asha@gmail.com", imtCse, "IMT2024001");
        mvc.perform(admission("Another", "Asha", "ASHA@gmail.com", mtCse.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A student with e-mail asha@gmail.com is already registered"));
        assertThat(studentRepo.count()).isEqualTo(1);
    }

    @Test
    void employeeEmailCannotBeAdmittedAsStudent() throws Exception {
        mvc.perform(admission("X", "Y", "accounts@gmail.com", imtCse.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isConflict());
    }

    @Test
    void fullDomainIsRejectedWith409_andNoOrphanPhotoLeftBehind() throws Exception {
        admitOk("First", "first@gmail.com", phd, "PH2024001");
        long filesBefore = countUploadedFiles();
        mvc.perform(admission("Second", "S", "second@gmail.com", phd.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("No seats left")));
        assertThat(countUploadedFiles()).isEqualTo(filesBefore);
    }

    @Test
    void unknownDomainIsRejectedWith404() throws Exception {
        mvc.perform(admission("A", "B", "a@gmail.com", 99999, png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void missingAndInvalidFieldsAreRejectedWith400() throws Exception {
        mvc.perform(multipart("/api/students").file(photoPart(png())).with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email is required"))
                .andExpect(jsonPath("$.fieldErrors.domainId").value("Domain is required"));

        mvc.perform(admission("Asha1", "Rao", "not-an-email", imtCse.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());

        mvc.perform(multipart("/api/students").file(photoPart(png()))
                        .param("firstName", "A").param("email", "a@gmail.com").param("domainId", "abc")
                        .with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.domainId").exists());
        assertThat(studentRepo.count()).isZero();
    }

    @Test
    void missingPhotoIsRejectedWith400() throws Exception {
        mvc.perform(multipart("/api/students")
                        .param("firstName", "Asha").param("email", "asha@gmail.com")
                        .param("domainId", String.valueOf(imtCse.getDomainId()))
                        .with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").value("Photograph is required"));
    }

    @Test
    void fakeImageIsRejectedWith400() throws Exception {
        byte[] notAnImage = "this is a text file pretending to be a jpg".getBytes();
        mvc.perform(admission("Asha", "Rao", "asha@gmail.com", imtCse.getDomainId(), notAnImage).with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").value("Photograph must be a JPEG or PNG image"));
    }

    @Test
    void tooLargePhotoIsRejected() throws Exception {
        byte[] big = new byte[3 * 1024 * 1024];
        byte[] header = png();
        System.arraycopy(header, 0, big, 0, header.length);
        mvc.perform(admission("Asha", "Rao", "asha@gmail.com", imtCse.getDomainId(), big).with(asAdmin()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.photo").value("Photograph must be at most 2 MB"));
    }

    @Test
    void notFoundAndBadIdsGiveCleanErrors() throws Exception {
        mvc.perform(get("/api/students/123456").with(asAdmin())).andExpect(status().isNotFound());
        mvc.perform(get("/api/students/abc").with(asAdmin())).andExpect(status().isBadRequest());
        mvc.perform(get("/api/students/me").with(asStudentAndAdmin("ghost@gmail.com"))).andExpect(status().isNotFound());
    }

    // ================================================================ security / RBAC

    @Test
    void notLoggedInGets401() throws Exception {
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
        mvc.perform(admission("A", "B", "a@gmail.com", imtCse.getDomainId(), png()).with(csrf()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserCannotAdmitOrListStudents() throws Exception {
        mvc.perform(admission("A", "B", "a@gmail.com", imtCse.getDomainId(), png()).with(asStudent("x@gmail.com")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/students").with(asStudent("x@gmail.com"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/domains").with(asStudent("x@gmail.com"))).andExpect(status().isForbidden());
        assertThat(studentRepo.count()).isZero();
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(admission("A", "B", "a@gmail.com", imtCse.getDomainId(), png()).with(asAdmin()))
                .andExpect(status().isForbidden());
        assertThat(studentRepo.count()).isZero();
    }

    @Test
    void oauthLoginStartRedirectsToGoogle() throws Exception {
        mvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("https://accounts.google.com/")));
    }

    // ================================================================ concurrency

    @Test
    void concurrentAdmissionsNeverExceedCapacityOrDuplicateRollNumbers() throws Exception {
        Domain small = domainRepo.save(new Domain("MS by Research CSE", 2024, 5, "B.Tech"));
        ExecutorService pool = Executors.newFixedThreadPool(8);
        List<Future<String>> results = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            final int n = i;
            results.add(pool.submit(() -> {
                StudentAdmissionRequest r = new StudentAdmissionRequest();
                r.setFirstName("Student");
                r.setLastName("N" + (char) ('A' + n));
                r.setEmail("student" + n + "@gmail.com");
                r.setDomainId(small.getDomainId());
                r.setPhoto(photoPart(png()));
                try {
                    return studentService.admitStudent(r).rollNumber();
                } catch (RuntimeException e) {
                    return "FAILED:" + e.getClass().getSimpleName();
                }
            }));
        }
        List<String> rolls = new ArrayList<>();
        for (Future<String> f : results) rolls.add(f.get(60, TimeUnit.SECONDS));
        pool.shutdown();

        List<String> admitted = rolls.stream().filter(r -> !r.startsWith("FAILED")).sorted().toList();
        assertThat(admitted).containsExactly("MS2024001", "MS2024002", "MS2024003", "MS2024004", "MS2024005");
        assertThat(rolls.stream().filter(r -> r.startsWith("FAILED")))
                .allMatch(r -> r.equals("FAILED:DomainCapacityExceededException"));
        assertThat(studentRepo.countByDomain_DomainId(small.getDomainId())).isEqualTo(5);
    }

    // ================================================================ helpers

    private void admitOk(String firstName, String email, Domain domain, String expectedRoll) throws Exception {
        mvc.perform(admission(firstName, "Test", email, domain.getDomainId(), png()).with(asAdmin()).with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rollNumber").value(expectedRoll));
    }

    private MockMultipartHttpServletRequestBuilder admission(String first, String last, String email,
                                                             Integer domainId, byte[] photo) {
        MockMultipartHttpServletRequestBuilder builder = multipart("/api/students");
        builder.file(photoPart(photo));
        builder.param("firstName", first);
        builder.param("lastName", last);
        builder.param("email", email);
        builder.param("domainId", String.valueOf(domainId));
        return builder;
    }

    private static MockMultipartFile photoPart(byte[] bytes) {
        return new MockMultipartFile("photo", "photo.png", "image/png", bytes);
    }

    private static byte[] png() {
        try {
            BufferedImage img = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private long countUploadedFiles() throws Exception {
        Path dir = Path.of(uploadDir).resolve("students");
        try (var files = Files.list(dir)) {
            return files.count();
        }
    }

    private static RequestPostProcessor asAdmin() {
        return oidcLogin().idToken(t -> t.claim("email", ADMIN_EMAIL))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private static RequestPostProcessor asStudent(String email) {
        return oidcLogin().idToken(t -> t.claim("email", email))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    private static RequestPostProcessor asStudentAndAdmin(String email) {
        return oidcLogin().idToken(t -> t.claim("email", email))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
