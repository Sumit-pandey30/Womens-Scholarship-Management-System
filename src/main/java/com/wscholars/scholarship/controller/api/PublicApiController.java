package com.wscholars.scholarship.controller.api;

import com.wscholars.scholarship.dto.api.ScholarshipDto;
import com.wscholars.scholarship.entity.Scholarship;
import com.wscholars.scholarship.service.ScholarshipService;
import com.wscholars.scholarship.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Public REST API endpoints for the landing page and open scholarship catalog.
 */
@RestController
@RequestMapping("/api/public")
public class PublicApiController {

    private final ScholarshipService scholarshipService;
    private final StudentService studentService;

    public PublicApiController(ScholarshipService scholarshipService, StudentService studentService) {
        this.scholarshipService = scholarshipService;
        this.studentService = studentService;
    }

    @GetMapping("/home")
    public ResponseEntity<Map<String, Object>> getHomeData() {
        List<Scholarship> scholarships = scholarshipService.getScholarships();
        double totalAwardPool = scholarships.stream().mapToDouble(Scholarship::getAmount).sum();
        List<ScholarshipDto> items = scholarships.stream().map(ScholarshipDto::fromPublic).toList();

        return ResponseEntity.ok(Map.of(
                "totalScholarships", items.size(),
                "totalStudents", studentService.getAllStudents().size(),
                "totalAwardPool", totalAwardPool,
                "scholarships", items
        ));
    }

    @GetMapping("/scholarships")
    public ResponseEntity<List<ScholarshipDto>> getPublicScholarships() {
        List<ScholarshipDto> items = scholarshipService.getScholarships().stream()
                .map(ScholarshipDto::fromPublic)
                .toList();
        return ResponseEntity.ok(items);
    }
}
