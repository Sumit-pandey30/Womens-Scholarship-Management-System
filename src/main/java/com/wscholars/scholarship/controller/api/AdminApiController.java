package com.wscholars.scholarship.controller.api;

import com.wscholars.scholarship.dto.ReportSummaryDto;
import com.wscholars.scholarship.dto.ScholarshipFormDto;
import com.wscholars.scholarship.dto.api.ApplicationDto;
import com.wscholars.scholarship.dto.api.ReviewRemarksDto;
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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API endpoints for authenticated Admin operations.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final StudentService studentService;
    private final ScholarshipService scholarshipService;
    private final ApplicationService applicationService;

    public AdminApiController(StudentService studentService,
                              ScholarshipService scholarshipService,
                              ApplicationService applicationService) {
        this.studentService = studentService;
        this.scholarshipService = scholarshipService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        ReportSummaryDto report = applicationService.generateReport();
        List<ApplicationDto> pendingApps = applicationService.getApplicationsByStatus(ApplicationStatus.PENDING)
                .stream().map(ApplicationDto::from).toList();
        List<StudentDto> students = studentService.getAllStudents().stream().map(StudentDto::from).toList();
        List<ScholarshipDto> scholarships = scholarshipService.getScholarships().stream()
                .map(ScholarshipDto::fromPublic).toList();

        return ResponseEntity.ok(Map.of(
                "report", report,
                "pendingApplications", pendingApps,
                "students", students,
                "scholarships", scholarships
        ));
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentDto>> getStudents(@RequestParam(required = false) String keyword,
                                                        @RequestParam(required = false) Double minPercentage,
                                                        @RequestParam(required = false) Double maxIncome) {
        List<Student> students;
        if (minPercentage != null && maxIncome != null) {
            students = studentService.searchStudents(minPercentage, maxIncome);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            students = studentService.searchStudents(keyword);
        } else {
            students = studentService.getAllStudents();
        }
        return ResponseEntity.ok(students.stream().map(StudentDto::from).toList());
    }

    @GetMapping("/scholarships")
    public ResponseEntity<List<ScholarshipDto>> getScholarships() {
        return ResponseEntity.ok(scholarshipService.getScholarships().stream()
                .map(ScholarshipDto::fromPublic)
                .toList());
    }

    @PostMapping("/scholarships")
    public ResponseEntity<Map<String, Object>> addScholarship(@Valid @RequestBody ScholarshipFormDto dto) {
        Scholarship created = scholarshipService.addScholarship(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Scholarship '" + created.getScholarshipName() + "' added successfully.",
                "scholarship", ScholarshipDto.fromPublic(created)
        ));
    }

    @PutMapping("/scholarships/{id}")
    public ResponseEntity<Map<String, Object>> updateScholarship(@PathVariable Long id,
                                                                 @Valid @RequestBody ScholarshipFormDto dto) {
        Scholarship updated = scholarshipService.updateScholarship(id, dto);
        return ResponseEntity.ok(Map.of(
                "message", "Scholarship " + updated.getScholarshipCode() + " updated successfully.",
                "scholarship", ScholarshipDto.fromPublic(updated)
        ));
    }

    @DeleteMapping("/scholarships/{id}")
    public ResponseEntity<Map<String, String>> deleteScholarship(@PathVariable Long id) {
        Scholarship existing = scholarshipService.getScholarshipById(id);
        String code = existing.getScholarshipCode();
        scholarshipService.deleteScholarship(id);
        return ResponseEntity.ok(Map.of("message", "Scholarship " + code + " deleted successfully."));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationDto>> getApplications(@RequestParam(defaultValue = "ALL") String status) {
        List<Application> apps;
        if ("ALL".equalsIgnoreCase(status)) {
            apps = applicationService.getAllApplications();
        } else {
            apps = applicationService.getApplicationsByStatus(ApplicationStatus.valueOf(status.toUpperCase()));
        }
        return ResponseEntity.ok(apps.stream().map(ApplicationDto::from).toList());
    }

    @PostMapping("/applications/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveApplication(@PathVariable Long id,
                                                                  @RequestBody(required = false) ReviewRemarksDto body) {
        String remarks = body != null ? body.getRemarks() : null;
        Application approved = applicationService.approveApplication(id, remarks);
        return ResponseEntity.ok(Map.of(
                "message", "Application " + approved.getApplicationCode() + " APPROVED.",
                "application", ApplicationDto.from(approved)
        ));
    }

    @PostMapping("/applications/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectApplication(@PathVariable Long id,
                                                                 @RequestBody ReviewRemarksDto body) {
        String remarks = body != null ? body.getRemarks() : null;
        Application rejected = applicationService.rejectApplication(id, remarks);
        return ResponseEntity.ok(Map.of(
                "message", "Application " + rejected.getApplicationCode() + " REJECTED.",
                "application", ApplicationDto.from(rejected)
        ));
    }

    @GetMapping("/reports")
    public ResponseEntity<ReportSummaryDto> reports() {
        return ResponseEntity.ok(applicationService.generateReport());
    }
}
