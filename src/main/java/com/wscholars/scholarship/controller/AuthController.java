package com.wscholars.scholarship.controller;

import com.wscholars.scholarship.dto.StudentRegistrationDto;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.exception.ScholarshipException;
import com.wscholars.scholarship.service.ScholarshipService;
import com.wscholars.scholarship.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles public routes: landing page, student registration, login portals, and access denied.
 */
@Controller
public class AuthController {

    private final StudentService studentService;
    private final ScholarshipService scholarshipService;

    public AuthController(StudentService studentService, ScholarshipService scholarshipService) {
        this.studentService = studentService;
        this.scholarshipService = scholarshipService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("scholarships", scholarshipService.getScholarships());
        return "index";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("studentForm")) {
            model.addAttribute("studentForm", new StudentRegistrationDto());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerStudent(@Valid @ModelAttribute("studentForm") StudentRegistrationDto studentForm,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            Student created = studentService.registerStudent(studentForm);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Registration successful! Your Student ID is " + created.getStudentCode()
                            + ". Please log in with your email or Student ID.");
            return "redirect:/login";
        } catch (ScholarshipException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("loginPortal", "STUDENT");
        return "login";
    }

    @GetMapping("/admin/login")
    public String showAdminLoginPage(Model model) {
        model.addAttribute("loginPortal", "ADMIN");
        return "login";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}
