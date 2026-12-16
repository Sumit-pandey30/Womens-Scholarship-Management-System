package com.wscholars.scholarship.controller;

import com.wscholars.scholarship.config.CustomUserDetails;
import com.wscholars.scholarship.dto.StudentProfileUpdateDto;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles authenticated Student dashboard, profile management, eligibility checks,
 * scholarship applications, and application status tracking.
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final ScholarshipService scholarshipService;
    private final ApplicationService applicationService;

    public StudentController(StudentService studentService,
                             ScholarshipService scholarshipService,
                             ApplicationService applicationService) {
        this.studentService = studentService;
        this.scholarshipService = scholarshipService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        Student student = studentService.getStudentByUserId(currentUser.getId());
        List<Scholarship> allScholarships = scholarshipService.getScholarships();
        List<Scholarship> eligibleScholarships = scholarshipService.getScholarships(student);
        List<Application> applications = applicationService.getApplicationsForStudentUser(currentUser.getId());

        long pendingCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.PENDING).count();
        long approvedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.APPROVED).count();
        long rejectedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();

        model.addAttribute("student", student);
        model.addAttribute("totalScholarships", allScholarships.size());
        model.addAttribute("eligibleCount", eligibleScholarships.size());
        model.addAttribute("applications", applications);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("rejectedCount", rejectedCount);
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        Student student = studentService.getStudentByUserId(currentUser.getId());
        if (!model.containsAttribute("profileForm")) {
            StudentProfileUpdateDto dto = new StudentProfileUpdateDto();
            dto.setFullName(student.getFullName());
            dto.setPhoneNumber(student.getPhoneNumber());
            dto.setCourse(student.getCourse());
            dto.setCollegeName(student.getCollegeName());
            dto.setAnnualFamilyIncome(student.getAnnualFamilyIncome());
            dto.setAcademicPercentage(student.getAcademicPercentage());
            model.addAttribute("profileForm", dto);
        }
        model.addAttribute("student", student);
        return "student/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @Valid @ModelAttribute("profileForm") StudentProfileUpdateDto profileForm,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Student student = studentService.getStudentByUserId(currentUser.getId());
        model.addAttribute("student", student);

        if (bindingResult.hasErrors()) {
            return "student/profile";
        }
        try {
            Student updated = studentService.updateProfile(currentUser.getId(), profileForm);
            currentUser.setFullName(updated.getFullName());
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
            return "redirect:/student/profile";
        } catch (ScholarshipException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "student/profile";
        }
    }

    @GetMapping("/scholarships")
    public String viewScholarships(@AuthenticationPrincipal CustomUserDetails currentUser,
                                   @RequestParam(defaultValue = "all") String filter,
                                   Model model) {
        Student student = studentService.getStudentByUserId(currentUser.getId());
        List<Scholarship> scholarships = "eligible".equalsIgnoreCase(filter)
                ? scholarshipService.getScholarships(student)
                : scholarshipService.getScholarships();
        Map<Long, Application> appliedMap = applicationService.getApplicationMapByScholarshipForUser(currentUser.getId());

        model.addAttribute("student", student);
        model.addAttribute("scholarships", scholarships);
        model.addAttribute("appliedMap", appliedMap);
        model.addAttribute("activeFilter", filter);
        return "student/scholarships";
    }

    @GetMapping("/eligibility")
    public String checkEligibility(@AuthenticationPrincipal CustomUserDetails currentUser,
                                   @RequestParam(required = false) Double simPct,
                                   @RequestParam(required = false) Double simIncome,
                                   Model model) {
        Student student = studentService.getStudentByUserId(currentUser.getId());
        boolean isSimulation = (simPct != null || simIncome != null);

        double evalPct = (simPct != null) ? simPct : student.getAcademicPercentage();
        double evalIncome = (simIncome != null) ? simIncome : student.getAnnualFamilyIncome();

        if (evalPct < 0.0 || evalPct > 100.0 || evalIncome < 0.0) {
            model.addAttribute("errorMessage",
                    "Simulation values must have percentage between 0 and 100 and non-negative income.");
            evalPct = student.getAcademicPercentage();
            evalIncome = student.getAnnualFamilyIncome();
            isSimulation = false;
        }

        List<Scholarship> allScholarships = scholarshipService.getScholarships();
        List<EligibilityResult> results = new ArrayList<>();
        long eligibleCount = 0;

        Map<Long, Application> appliedMap = applicationService.getApplicationMapByScholarshipForUser(currentUser.getId());

        for (Scholarship sch : allScholarships) {
            boolean eligible = sch.isEligible(evalPct, evalIncome);
            if (eligible) {
                eligibleCount++;
            }
            results.add(new EligibilityResult(
                    sch,
                    eligible,
                    eligible ? "Meets all academic & income requirements." : sch.getIneligibilityReason(evalPct, evalIncome),
                    appliedMap.get(sch.getId())
            ));
        }

        model.addAttribute("student", student);
        model.addAttribute("evalPct", evalPct);
        model.addAttribute("evalIncome", evalIncome);
        model.addAttribute("isSimulation", isSimulation);
        model.addAttribute("results", results);
        model.addAttribute("eligibleCount", eligibleCount);
        model.addAttribute("totalCount", allScholarships.size());
        return "student/eligibility";
    }

    @PostMapping("/apply/{scholarshipId}")
    public String applyForScholarship(@AuthenticationPrincipal CustomUserDetails currentUser,
                                      @PathVariable Long scholarshipId,
                                      RedirectAttributes redirectAttributes) {
        try {
            Application app = applicationService.applyForScholarship(currentUser.getId(), scholarshipId);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Application submitted successfully! Application ID: " + app.getApplicationCode()
                            + " (Status: " + app.getStatus() + ").");
            return "redirect:/student/applications";
        } catch (ScholarshipException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/student/scholarships";
        }
    }

    @GetMapping("/applications")
    public String myApplications(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        Student student = studentService.getStudentByUserId(currentUser.getId());
        List<Application> applications = applicationService.getApplicationsForStudentUser(currentUser.getId());

        long pendingCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.PENDING).count();
        long approvedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.APPROVED).count();
        long rejectedCount = applications.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();

        model.addAttribute("student", student);
        model.addAttribute("applications", applications);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("rejectedCount", rejectedCount);
        return "student/applications";
    }

    /**
     * View helper representing a scholarship's eligibility check outcome for a student.
     */
    public record EligibilityResult(
            Scholarship scholarship,
            boolean eligible,
            String message,
            Application existingApplication
    ) {
    }
}
