package com.wscholars.scholarship.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Student profile entity linked 1-to-1 with User and 1-to-many with Application.
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 120)
    private String course;

    @Column(name = "college_name", nullable = false, length = 180)
    private String collegeName;

    @Column(name = "annual_family_income", nullable = false)
    private double annualFamilyIncome;

    @Column(name = "academic_percentage", nullable = false)
    private double academicPercentage;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Application> applications = new ArrayList<>();

    public Student() {
    }

    public Student(User user, String course, String collegeName,
                   double annualFamilyIncome, double academicPercentage) {
        this.user = user;
        this.course = course;
        this.collegeName = collegeName;
        this.annualFamilyIncome = annualFamilyIncome;
        this.academicPercentage = academicPercentage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getStudentCode() {
        return user != null ? user.getUserCode() : "";
    }

    public String getFullName() {
        return user != null ? user.getFullName() : "";
    }

    public String getEmail() {
        return user != null ? user.getEmail() : "";
    }

    public String getPhoneNumber() {
        return user != null ? user.getPhoneNumber() : "";
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getCollegeName() {
        return collegeName;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public double getAnnualFamilyIncome() {
        return annualFamilyIncome;
    }

    public void setAnnualFamilyIncome(double annualFamilyIncome) {
        this.annualFamilyIncome = annualFamilyIncome;
    }

    public double getAcademicPercentage() {
        return academicPercentage;
    }

    public void setAcademicPercentage(double academicPercentage) {
        this.academicPercentage = academicPercentage;
    }

    public List<Application> getApplications() {
        return applications;
    }

    public void setApplications(List<Application> applications) {
        this.applications = applications;
    }
}
