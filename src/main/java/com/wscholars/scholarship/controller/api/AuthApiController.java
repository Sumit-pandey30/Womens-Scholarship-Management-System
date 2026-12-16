package com.wscholars.scholarship.controller.api;

import com.wscholars.scholarship.config.CustomUserDetails;
import com.wscholars.scholarship.dto.StudentRegistrationDto;
import com.wscholars.scholarship.dto.api.AuthUserDto;
import com.wscholars.scholarship.dto.api.LoginRequestDto;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST endpoints for SPA authentication, registration, session status, and CSRF initialization.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final StudentService studentService;
    private final AuthenticationManager authenticationManager;

    public AuthApiController(StudentService studentService, AuthenticationManager authenticationManager) {
        this.studentService = studentService;
        this.authenticationManager = authenticationManager;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(CsrfToken token) {
        return ResponseEntity.ok(Map.of("token", token.getToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentUser(@AuthenticationPrincipal CustomUserDetails user) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (user == null) {
            body.put("authenticated", false);
            body.put("user", null);
            return ResponseEntity.ok(body);
        }
        body.put("authenticated", true);
        body.put("user", new AuthUserDto(
                user.getId(),
                user.getUserCode(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
        ));
        return ResponseEntity.ok(body);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody StudentRegistrationDto dto) {
        Student created = studentService.registerStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Registration successful! Your Student ID is " + created.getStudentCode() + ".",
                "studentCode", created.getStudentCode(),
                "email", created.getEmail()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto requestDto,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        requestDto.getIdentifier().trim(),
                        requestDto.getPassword()
                )
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        if (requestDto.getPortal() != null && !requestDto.getPortal().isBlank()) {
            String requestedPortal = requestDto.getPortal().trim().toUpperCase();
            if (!principal.getRole().name().equals(requestedPortal)) {
                String expectedTab = "ADMIN".equals(principal.getRole().name()) ? "Admin Login" : "Student Login";
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                        "message", "Role mismatch: Please switch to the " + expectedTab + " tab for this account."
                ));
            }
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        return ResponseEntity.ok(new AuthUserDto(
                principal.getId(),
                principal.getUserCode(),
                principal.getFullName(),
                principal.getEmail(),
                principal.getRole().name()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }
}
