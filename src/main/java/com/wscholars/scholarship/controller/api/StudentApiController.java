package com.wscholars.scholarship.controller.api;

import com.wscholars.scholarship.config.CustomUserDetails;
import com.wscholars.scholarship.dto.StudentProfileUpdateDto;
import com.wscholars.scholarship.dto.api.ApplicationDto;
import com.wscholars.scholarship.dto.api.ScholarshipDto;
import com.wscholars.scholarship.dto.api.StudentDto;
import com.wscholars.scholarship.entity.Application;
import com.wscholars.scholarship.entity.ApplicationStatus;
import com.wscholars.scholarship.entity.Scholarship;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.service.ApplicationService;
import com.wscholars.scholarship.service.ScholarshipService;
import com.wscholars.scholarship.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API endpoints for authenticated Student features.
 */
@RestController
@RequestMapping("/api/student")
public class StudentApiController {

    private final StudentService studentService;
    private final ScholarshipService scholarshipService;
    private final ApplicationService applicationService;

    public StudentApiController(StudentService studentService,
                                ScholarshipService scholarshipService,
                                ApplicationService applicationService) {
        this.studentService = studentService;
        this.scholarshipService = scholarshipService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(@AuthenticationPrincipal CustomUserDetails user) {
        Student student = studentService.getStudentByUserId(user.getId());
        List<Scholarship> allScholarships = scholarshipService.getScholarships();
        List<Application> applications = applicationService.getApplicationsForStudentUser(user.getId());
        Map<Long, Application> appliedMap = applicationService.getApplicationMapByScholarshipForUser(user.getId());

        long pendingCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.PENDING).count();
        long approvedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.APPROVED).count();
        long rejectedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();
        long eligibleCount = allScholarships.stream().filter(s -> s.isEligible(student)).count();

        List<ScholarshipDto> scholarshipDtos = allScholarships.stream()
                .map(s -> toStudentScholarshipDto(s, student, appliedMap.get(s.getId())))
                .toList();
        List<ApplicationDto> applicationDtos = applications.stream().map(ApplicationDto::from).toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("student", StudentDto.from(student));
        response.put("totalApplications", applicationDtos.size());
        response.put("pendingCount", pendingCount);
        response.put("approvedCount", approvedCount);
        response.put("rejectedCount", rejectedCount);
        response.put("totalScholarships", allScholarships.size());
        response.put("eligibleCount", eligibleCount);
        response.put("availableScholarships", scholarshipDtos);
        response.put("recentApplications", applicationDtos);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<StudentDto> getProfile(@AuthenticationPrincipal CustomUserDetails user) {
        Student student = studentService.getStudentByUserId(user.getId());
        return ResponseEntity.ok(StudentDto.from(student));
    }

    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@AuthenticationPrincipal CustomUserDetails user,
                                                             @Valid @RequestBody StudentProfileUpdateDto dto) {
        Student updated = studentService.updateProfile(user.getId(), dto);
        user.setFullName(updated.getFullName());
        return ResponseEntity.ok(Map.of(
                "message", "Profile updated successfully!",
                "student", StudentDto.from(updated)
        ));
    }

    @GetMapping("/scholarships")
    public ResponseEntity<Map<String, Object>> getScholarships(@AuthenticationPrincipal CustomUserDetails user,
                                                               @RequestParam(required = false) String search,
                                                               @RequestParam(defaultValue = "all") String filter) {
        Student student = studentService.getStudentByUserId(user.getId());
        List<Scholarship> source = "eligible".equalsIgnoreCase(filter)
                ? scholarshipService.getScholarships(student)
                : scholarshipService.getScholarships();
        Map<Long, Application> appliedMap = applicationService.getApplicationMapByScholarshipForUser(user.getId());

        String kw = (search != null) ? search.trim().toLowerCase() : "";
        List<ScholarshipDto> list = source.stream()
                .filter(s -> kw.isEmpty()
                        || s.getScholarshipName().toLowerCase().contains(kw)
                        || s.getScholarshipCode().toLowerCase().contains(kw)
                        || s.getDescription().toLowerCase().contains(kw)
                        || s.getEligibilityCriteria().toLowerCase().contains(kw))
                .map(s -> toStudentScholarshipDto(s, student, appliedMap.get(s.getId())))
                .toList();

        return ResponseEntity.ok(Map.of(
                "student", StudentDto.from(student),
                "scholarships", list
        ));
    }

    @PostMapping("/apply/{scholarshipId}")
    public ResponseEntity<Map<String, Object>> apply(@AuthenticationPrincipal CustomUserDetails user,
                                                     @PathVariable Long scholarshipId) {
        Application created = applicationService.applyForScholarship(user.getId(), scholarshipId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Application submitted successfully! Application ID: " + created.getApplicationCode(),
                "application", ApplicationDto.from(created)
        ));
    }

    @GetMapping("/applications")
    public ResponseEntity<Map<String, Object>> myApplications(@AuthenticationPrincipal CustomUserDetails user) {
        List<Application> applications = applicationService.getApplicationsForStudentUser(user.getId());
        long pendingCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.PENDING).count();
        long approvedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.APPROVED).count();
        long rejectedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();

        return ResponseEntity.ok(Map.of(
                "totalCount", applications.size(),
                "pendingCount", pendingCount,
                "approvedCount", approvedCount,
                "rejectedCount", rejectedCount,
                "applications", applications.stream().map(ApplicationDto::from).toList()
        ));
    }

    private ScholarshipDto toStudentScholarshipDto(Scholarship s, Student student, Application existing) {
        boolean eligible = s.isEligible(student);
        return new ScholarshipDto(
                s.getId(),
                s.getScholarshipCode(),
                s.getScholarshipName(),
                s.getDescription(),
                s.getAmount(),
                s.getMinimumPercentage(),
                s.getMaxFamilyIncome(),
                s.getEligibilityCriteria(),
                eligible,
                eligible ? null : s.getIneligibilityReason(student),
                existing != null,
                existing != null ? existing.getApplicationCode() : null,
                existing != null ? existing.getStatus().name() : null
        );
    }
}
