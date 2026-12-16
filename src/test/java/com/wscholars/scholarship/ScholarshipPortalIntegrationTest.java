package com.wscholars.scholarship;

import com.wscholars.scholarship.entity.*;
import com.wscholars.scholarship.repository.ApplicationRepository;
import com.wscholars.scholarship.repository.ScholarshipRepository;
import com.wscholars.scholarship.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ScholarshipPortalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ScholarshipRepository scholarshipRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void fullEndToEndWorkflow_registrationLoginApplyAdminApprovalAndReports() throws Exception {
        // 1. Public pages load
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pragati Women STEM Scholarship")));

        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/login")).andExpect(status().isOk());
        mockMvc.perform(get("/register")).andExpect(status().isOk());

        // 2. Unauthenticated access to protected endpoints redirects to /login
        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection());

        // 3. Student registration validation failure (bad email + negative income)
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Sneha Patel")
                        .param("email", "bad-email")
                        .param("password", "Sneha@123")
                        .param("phoneNumber", "9876501234")
                        .param("course", "B.Tech CSE")
                        .param("collegeName", "NIT Surat")
                        .param("annualFamilyIncome", "-500")
                        .param("academicPercentage", "82.5"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("studentForm", "email", "annualFamilyIncome"));

        // 4. Successful student registration with BCrypt hashed password
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Sneha Patel")
                        .param("email", "sneha@college.edu")
                        .param("password", "Sneha@123")
                        .param("phoneNumber", "9876501234")
                        .param("course", "B.Tech CSE")
                        .param("collegeName", "NIT Surat")
                        .param("annualFamilyIncome", "250000")
                        .param("academicPercentage", "82.5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        User snehaUser = userRepository.findByEmailIgnoreCase("sneha@college.edu").orElseThrow();
        assertTrue(passwordEncoder.matches("Sneha@123", snehaUser.getPassword()));
        assertNotEquals("Sneha@123", snehaUser.getPassword());

        // 5. Duplicate registration rejected
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Sneha Copy")
                        .param("email", "sneha@college.edu")
                        .param("password", "Sneha@123")
                        .param("phoneNumber", "9876509999")
                        .param("course", "B.Tech IT")
                        .param("collegeName", "NIT Surat")
                        .param("annualFamilyIncome", "200000")
                        .param("academicPercentage", "85.0"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Duplicate registration rejected")));

        // 6. Invalid student login fails cleanly
        mockMvc.perform(post("/perform-login")
                        .with(csrf())
                        .param("loginPortal", "STUDENT")
                        .param("identifier", "sneha@college.edu")
                        .param("password", "WrongPass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        // 7. Valid student login succeeds & accesses dashboard
        MvcResult studentLoginResult = mockMvc.perform(post("/perform-login")
                        .with(csrf())
                        .param("loginPortal", "STUDENT")
                        .param("identifier", "sneha@college.edu")
                        .param("password", "Sneha@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/dashboard"))
                .andReturn();

        MockHttpSession studentSession = (MockHttpSession) studentLoginResult.getRequest().getSession(false);
        assertNotNull(studentSession);

        // Student cannot access Admin pages
        mockMvc.perform(get("/admin/dashboard").session(studentSession))
                .andExpect(status().isForbidden());

        // Student dashboard, profile, scholarships, eligibility load properly
        mockMvc.perform(get("/student/dashboard").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sneha Patel")));

        mockMvc.perform(get("/student/scholarships").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pragati Women STEM Scholarship")));

        mockMvc.perform(get("/student/eligibility").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3 of 5 Eligible")));

        // 8. Eligible application succeeds
        Scholarship sch101 = scholarshipRepository.findByScholarshipCodeIgnoreCase("SCH101").orElseThrow();
        Scholarship sch102 = scholarshipRepository.findByScholarshipCodeIgnoreCase("SCH102").orElseThrow();
        Scholarship sch104 = scholarshipRepository.findByScholarshipCodeIgnoreCase("SCH104").orElseThrow();

        mockMvc.perform(post("/student/apply/" + sch101.getId())
                        .with(csrf())
                        .session(studentSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/applications"));

        // 9. Duplicate application rejected
        mockMvc.perform(post("/student/apply/" + sch101.getId())
                        .with(csrf())
                        .session(studentSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/scholarships"))
                .andExpect(flash().attribute("errorMessage", containsString("Duplicate application rejected")));

        // 10. Ineligible application rejected (SCH104 requires 88%)
        mockMvc.perform(post("/student/apply/" + sch104.getId())
                        .with(csrf())
                        .session(studentSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/scholarships"))
                .andExpect(flash().attribute("errorMessage", containsString("Not eligible")));

        // Apply to second eligible scholarship (SCH102) so we can test admin rejection too
        mockMvc.perform(post("/student/apply/" + sch102.getId())
                        .with(csrf())
                        .session(studentSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/applications"));

        // Update student profile
        mockMvc.perform(post("/student/profile")
                        .with(csrf())
                        .session(studentSession)
                        .param("fullName", "Sneha Patel")
                        .param("phoneNumber", "9876501234")
                        .param("course", "B.Tech CSE")
                        .param("collegeName", "NIT Surat")
                        .param("annualFamilyIncome", "220000")
                        .param("academicPercentage", "82.5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/profile"));

        // 11. Admin login (invalid then valid)
        mockMvc.perform(post("/perform-login")
                        .with(csrf())
                        .param("loginPortal", "ADMIN")
                        .param("identifier", "admin@wscholars.org")
                        .param("password", "WrongAdmin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login?error=true"));

        MvcResult adminLoginResult = mockMvc.perform(post("/perform-login")
                        .with(csrf())
                        .param("loginPortal", "ADMIN")
                        .param("identifier", "admin@wscholars.org")
                        .param("password", "Admin@123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andReturn();

        MockHttpSession adminSession = (MockHttpSession) adminLoginResult.getRequest().getSession(false);
        assertNotNull(adminSession);

        // Admin views dashboard, students search, and reports
        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Pending Applications Queue")));

        mockMvc.perform(get("/admin/students").param("keyword", "Sneha").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("sneha@college.edu")));

        // Admin adds, edits, and deletes a scholarship
        mockMvc.perform(post("/admin/scholarships/new")
                        .with(csrf())
                        .session(adminSession)
                        .param("scholarshipName", "Women Cloud Innovators Grant")
                        .param("description", "Grant for women building cloud projects")
                        .param("amount", "45000")
                        .param("minimumPercentage", "70")
                        .param("maxFamilyIncome", "400000")
                        .param("eligibilityCriteria", "Female student >= 70%"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/scholarships"));

        Scholarship addedSch = scholarshipRepository.findAllByOrderByIdAsc().stream()
                .filter(s -> s.getScholarshipName().equals("Women Cloud Innovators Grant"))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/admin/scholarships/edit/" + addedSch.getId())
                        .with(csrf())
                        .session(adminSession)
                        .param("scholarshipName", "Women Cloud Innovators Grant Updated")
                        .param("description", "Updated description")
                        .param("amount", "48000")
                        .param("minimumPercentage", "70")
                        .param("maxFamilyIncome", "400000")
                        .param("eligibilityCriteria", "Female student >= 70%"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/scholarships"));

        mockMvc.perform(post("/admin/scholarships/delete/" + addedSch.getId())
                        .with(csrf())
                        .session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/scholarships"));

        // 12. Admin approves APP for SCH101 and rejects APP for SCH102
        Application appForSch101 = applicationRepository.findAllWithDetails().stream()
                .filter(a -> a.getStudent().getEmail().equals("sneha@college.edu")
                        && a.getScholarship().getId().equals(sch101.getId()))
                .findFirst().orElseThrow();
        Application appForSch102 = applicationRepository.findAllWithDetails().stream()
                .filter(a -> a.getStudent().getEmail().equals("sneha@college.edu")
                        && a.getScholarship().getId().equals(sch102.getId()))
                .findFirst().orElseThrow();

        mockMvc.perform(post("/admin/applications/" + appForSch101.getId() + "/approve")
                        .with(csrf())
                        .session(adminSession)
                        .param("remarks", "Marksheet verified"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/admin/applications/" + appForSch102.getId() + "/reject")
                        .with(csrf())
                        .session(adminSession)
                        .param("remarks", "Income certificate expired"))
                .andExpect(status().is3xxRedirection());

        // Reports reflect approved grant amount
        mockMvc.perform(get("/admin/reports").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("50,000.00")));

        // 13. Student sees updated APPROVED and REJECTED status + remarks
        mockMvc.perform(get("/student/applications").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("APPROVED")))
                .andExpect(content().string(containsString("Marksheet verified")))
                .andExpect(content().string(containsString("REJECTED")))
                .andExpect(content().string(containsString("Income certificate expired")));
    }
}
