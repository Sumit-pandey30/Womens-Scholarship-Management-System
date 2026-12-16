package com.wscholars.scholarship.dto;

import jakarta.validation.constraints.*;

/**
 * Form-backing DTO for creating and editing scholarships by Admin.
 */
public class ScholarshipFormDto {

    private Long id;

    private String scholarshipCode;

    @NotBlank(message = "Scholarship name is required.")
    @Size(max = 150, message = "Scholarship name must not exceed 150 characters.")
    private String scholarshipName;

    @NotBlank(message = "Description is required.")
    @Size(max = 1000, message = "Description must not exceed 1000 characters.")
    private String description;

    @NotNull(message = "Scholarship amount is required.")
    @DecimalMin(value = "1.0", inclusive = true, message = "Scholarship amount must be greater than 0.")
    private Double amount;

    @NotNull(message = "Minimum percentage is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Minimum percentage must be between 0 and 100.")
    @DecimalMax(value = "100.0", inclusive = true, message = "Minimum percentage must be between 0 and 100.")
    private Double minimumPercentage;

    @NotNull(message = "Maximum family income is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Maximum family income cannot be negative.")
    private Double maxFamilyIncome;

    @NotBlank(message = "Eligibility criteria summary is required.")
    @Size(max = 1000, message = "Eligibility criteria must not exceed 1000 characters.")
    private String eligibilityCriteria;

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

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getMinimumPercentage() {
        return minimumPercentage;
    }

    public void setMinimumPercentage(Double minimumPercentage) {
        this.minimumPercentage = minimumPercentage;
    }

    public Double getMaxFamilyIncome() {
        return maxFamilyIncome;
    }

    public void setMaxFamilyIncome(Double maxFamilyIncome) {
        this.maxFamilyIncome = maxFamilyIncome;
    }

    public String getEligibilityCriteria() {
        return eligibilityCriteria;
    }

    public void setEligibilityCriteria(String eligibilityCriteria) {
        this.eligibilityCriteria = eligibilityCriteria;
    }
}
