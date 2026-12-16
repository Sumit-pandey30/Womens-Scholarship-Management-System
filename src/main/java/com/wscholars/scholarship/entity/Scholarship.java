package com.wscholars.scholarship.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Scholarship scheme entity storing eligibility thresholds and award amount.
 */
@Entity
@Table(name = "scholarships")
public class Scholarship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scholarship_code", nullable = false, unique = true, length = 20)
    private String scholarshipCode;

    @Column(name = "scholarship_name", nullable = false, unique = true, length = 150)
    private String scholarshipName;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private double amount;

    @Column(name = "minimum_percentage", nullable = false)
    private double minimumPercentage;

    @Column(name = "max_family_income", nullable = false)
    private double maxFamilyIncome;

    @Column(name = "eligibility_criteria", nullable = false, length = 1000)
    private String eligibilityCriteria;

    @OneToMany(mappedBy = "scholarship", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Application> applications = new ArrayList<>();

    public Scholarship() {
    }

    public Scholarship(String scholarshipCode, String scholarshipName, String description,
                       double amount, double minimumPercentage, double maxFamilyIncome,
                       String eligibilityCriteria) {
        this.scholarshipCode = scholarshipCode;
        this.scholarshipName = scholarshipName;
        this.description = description;
        this.amount = amount;
        this.minimumPercentage = minimumPercentage;
        this.maxFamilyIncome = maxFamilyIncome;
        this.eligibilityCriteria = eligibilityCriteria;
    }

    /**
     * Preserved eligibility check logic from Core Java domain model.
     */
    public boolean isEligible(Student student) {
        if (student == null) {
            return false;
        }
        return isEligible(student.getAcademicPercentage(), student.getAnnualFamilyIncome());
    }

    /**
     * Overloaded eligibility evaluation for percentage/income simulations.
     */
    public boolean isEligible(double academicPercentage, double annualFamilyIncome) {
        return academicPercentage >= this.minimumPercentage
                && annualFamilyIncome <= this.maxFamilyIncome;
    }

    /**
     * Explains why a student is ineligible for this scholarship.
     */
    public String getIneligibilityReason(Student student) {
        if (student == null) {
            return "Student profile not found.";
        }
        return getIneligibilityReason(student.getAcademicPercentage(), student.getAnnualFamilyIncome());
    }

    public String getIneligibilityReason(double academicPercentage, double annualFamilyIncome) {
        StringBuilder reason = new StringBuilder();
        if (academicPercentage < this.minimumPercentage) {
            reason.append(String.format("Academic percentage (%.2f%%) is below minimum required (%.2f%%).",
                    academicPercentage, this.minimumPercentage));
        }
        if (annualFamilyIncome > this.maxFamilyIncome) {
            if (reason.length() > 0) {
                reason.append(" ");
            }
            reason.append(String.format("Annual family income (Rs. %.2f) exceeds maximum limit (Rs. %.2f).",
                    annualFamilyIncome, this.maxFamilyIncome));
        }
        return reason.toString();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getScholarshipCode() {
        return scholarshipCode;
    }

    public void setScholarshipCode(String scholarshipCode) {
        this.scholarshipCode = scholarshipCode;
    }

    public String getScholarshipName() {
        return scholarshipName;
    }

    public void setScholarshipName(String scholarshipName) {
        this.scholarshipName = scholarshipName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getMinimumPercentage() {
        return minimumPercentage;
    }

    public void setMinimumPercentage(double minimumPercentage) {
        this.minimumPercentage = minimumPercentage;
    }

    public double getMaxFamilyIncome() {
        return maxFamilyIncome;
    }

    public void setMaxFamilyIncome(double maxFamilyIncome) {
        this.maxFamilyIncome = maxFamilyIncome;
    }

    public String getEligibilityCriteria() {
        return eligibilityCriteria;
    }

    public void setEligibilityCriteria(String eligibilityCriteria) {
        this.eligibilityCriteria = eligibilityCriteria;
    }

    public List<Application> getApplications() {
        return applications;
    }

    public void setApplications(List<Application> applications) {
        this.applications = applications;
    }
}
