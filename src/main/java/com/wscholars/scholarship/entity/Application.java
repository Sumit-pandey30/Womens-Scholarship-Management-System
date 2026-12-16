package com.wscholars.scholarship.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Scholarship application entity linking a Student and a Scholarship.
 * Enforces uniqueness of (student_id, scholarship_id) at the database level.
 */
@Entity
@Table(
        name = "applications",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_application_student_scholarship",
                columnNames = {"student_id", "scholarship_id"}
        )
)
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "application_code", nullable = false, unique = true, length = 20)
    private String applicationCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scholarship_id", nullable = false)
    private Scholarship scholarship;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status;

    @Column(name = "admin_remarks", nullable = false, length = 500)
    private String adminRemarks;

    public Application() {
    }

    public Application(String applicationCode, Student student, Scholarship scholarship) {
        this(applicationCode, student, scholarship, LocalDate.now(),
                ApplicationStatus.PENDING, "Application submitted. Pending admin review.");
    }

    public Application(String applicationCode, Student student, Scholarship scholarship,
                       LocalDate applicationDate, ApplicationStatus status, String adminRemarks) {
        this.applicationCode = applicationCode;
        this.student = student;
        this.scholarship = scholarship;
        this.applicationDate = applicationDate;
        this.status = status;
        this.adminRemarks = adminRemarks;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getApplicationCode() {
        return applicationCode;
    }

    public void setApplicationCode(String applicationCode) {
        this.applicationCode = applicationCode;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Scholarship getScholarship() {
        return scholarship;
    }

    public void setScholarship(Scholarship scholarship) {
        this.scholarship = scholarship;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }
}
