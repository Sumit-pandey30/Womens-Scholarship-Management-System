package com.wscholars.scholarship.controller;

import com.wscholars.scholarship.config.CustomUserDetails;
import com.wscholars.scholarship.dto.ReportSummaryDto;
import com.wscholars.scholarship.dto.ScholarshipFormDto;
import com.wscholars.scholarship.entity.Application;
import com.wscholars.scholarship.entity.ApplicationStatus;
import com.wscholars.scholarship.entity.Scholarship;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.exception.ScholarshipException;
import com.wscholars.scholarship.service.ApplicationService;
import com.wscholars.scholarship.service.ScholarshipService;
import com.wscholars.scholarship.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Handles Admin dashboard, student management/search, scholarship CRUD,
 * application approval/rejection, and reporting.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final StudentService studentService;
    private final ScholarshipService scholarshipService;
    private final ApplicationService applicationService;

    public AdminController(StudentService studentService,
                           ScholarshipService scholarshipService,
                           ApplicationService applicationService) {
        this.studentService = studentService;
        this.scholarshipService = scholarshipService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails adminUser, Model model) {
        ReportSummaryDto report = applicationService.generateReport();
        List<Application> pendingApplications = applicationService.getApplicationsByStatus(ApplicationStatus.PENDING);

        model.addAttribute("adminName", adminUser.getFullName());
        model.addAttribute("adminCode", adminUser.getUserCode());
        model.addAttribute("report", report);
        model.addAttribute("pendingApplications", pendingApplications);
        return "admin/dashboard";
    }

    @GetMapping("/students")
    public String manageStudents(@RequestParam(required = false) String keyword,
                                 @RequestParam(required = false) Double minPercentage,
                                 @RequestParam(required = false) Double maxIncome,
                                 Model model) {
        List<Student> students;
        try {
            if (minPercentage != null && maxIncome != null) {
                students = studentService.searchStudents(minPercentage, maxIncome);
            } else if (keyword != null && !keyword.trim().isEmpty()) {
                students = studentService.searchStudents(keyword);
            } else {
                students = studentService.getAllStudents();
            }
        } catch (ScholarshipException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            students = studentService.getAllStudents();
        }

        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPercentage", minPercentage);
        model.addAttribute("maxIncome", maxIncome);
        return "admin/students";
    }

    @GetMapping("/scholarships")
    public String listScholarships(Model model) {
        model.addAttribute("scholarships", scholarshipService.getScholarships());
        return "admin/scholarships";
    }

    @GetMapping("/scholarships/new")
    public String showNewScholarshipForm(Model model) {
        model.addAttribute("scholarshipForm", new ScholarshipFormDto());
        model.addAttribute("isEdit", false);
        return "admin/scholarship-form";
    }

    @PostMapping("/scholarships/new")
    public String createScholarship(@Valid @ModelAttribute("scholarshipForm") ScholarshipFormDto form,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        model.addAttribute("isEdit", false);
        if (bindingResult.hasErrors()) {
            return "admin/scholarship-form";
        }
        try {
            Scholarship created = scholarshipService.addScholarship(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Scholarship '" + created.getScholarshipName() + "' (" + created.getScholarshipCode() + ") added successfully!");
            return "redirect:/admin/scholarships";
        } catch (ScholarshipException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/scholarship-form";
        }
    }

    @GetMapping("/scholarships/edit/{id}")
    public String showEditScholarshipForm(@PathVariable Long id, Model model) {
        Scholarship sch = scholarshipService.getScholarshipById(id);
        ScholarshipFormDto dto = new ScholarshipFormDto();
        dto.setId(sch.getId());
        dto.setScholarshipCode(sch.getScholarshipCode());
        dto.setScholarshipName(sch.getScholarshipName());
        dto.setDescription(sch.getDescription());
        dto.setAmount(sch.getAmount());
        dto.setMinimumPercentage(sch.getMinimumPercentage());
        dto.setMaxFamilyIncome(sch.getMaxFamilyIncome());
        dto.setEligibilityCriteria(sch.getEligibilityCriteria());

        model.addAttribute("scholarshipForm", dto);
        model.addAttribute("isEdit", true);
        return "admin/scholarship-form";
    }

    @PostMapping("/scholarships/edit/{id}")
    public String updateScholarship(@PathVariable Long id,
                                    @Valid @ModelAttribute("scholarshipForm") ScholarshipFormDto form,
                                    BindingResult bindingResult,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        model.addAttribute("isEdit", true);
        if (bindingResult.hasErrors()) {
            return "admin/scholarship-form";
        }
        try {
            Scholarship updated = scholarshipService.updateScholarship(id, form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Scholarship " + updated.getScholarshipCode() + " updated successfully!");
            return "redirect:/admin/scholarships";
        } catch (ScholarshipException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "admin/scholarship-form";
        }
    }

    @PostMapping("/scholarships/delete/{id}")
    public String deleteScholarship(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Scholarship sch = scholarshipService.getScholarshipById(id);
            String code = sch.getScholarshipCode();
            scholarshipService.deleteScholarship(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Scholarship " + code + " deleted successfully.");
        } catch (ScholarshipException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/scholarships";
    }

    @GetMapping("/applications")
    public String viewApplications(@RequestParam(defaultValue = "ALL") String status, Model model) {
        List<Application> applications;
        String activeStatus = status.toUpperCase();
        try {
            if ("ALL".equals(activeStatus)) {
                applications = applicationService.getAllApplications();
            } else {
                applications = applicationService.getApplicationsByStatus(ApplicationStatus.valueOf(activeStatus));
            }
        } catch (IllegalArgumentException ex) {
            activeStatus = "ALL";
            applications = applicationService.getAllApplications();
        }

        model.addAttribute("applications", applications);
        model.addAttribute("activeStatus", activeStatus);
        return "admin/applications";
    }

    @PostMapping("/applications/{id}/approve")
    public String approveApplication(@PathVariable Long id,
                                     @RequestParam(required = false) String remarks,
                                     @RequestParam(defaultValue = "/admin/applications") String redirectTo,
                                     RedirectAttributes redirectAttributes) {
        try {
            Application approved = applicationService.approveApplication(id, remarks);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application " + approved.getApplicationCode() + " has been APPROVED.");
        } catch (ScholarshipException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeRedirect(redirectTo);
    }

    @PostMapping("/applications/{id}/reject")
    public String rejectApplication(@PathVariable Long id,
                                    @RequestParam String remarks,
                                    @RequestParam(defaultValue = "/admin/applications") String redirectTo,
                                    RedirectAttributes redirectAttributes) {
        try {
            Application rejected = applicationService.rejectApplication(id, remarks);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application " + rejected.getApplicationCode() + " has been REJECTED.");
        } catch (ScholarshipException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:" + sanitizeRedirect(redirectTo);
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("report", applicationService.generateReport());
        return "admin/reports";
    }

    private String sanitizeRedirect(String redirectTo) {
        if (redirectTo != null && (redirectTo.equals("/admin/dashboard") || redirectTo.equals("/admin/applications"))) {
            return redirectTo;
        }
        return "/admin/applications";
    }
}
