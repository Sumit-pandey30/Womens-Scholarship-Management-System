package com.wscholars.scholarship.dto;

import jakarta.validation.constraints.*;

/**
 * Form-backing DTO for student registration with server-side validation.
 */
public class StudentRegistrationDto {

    @NotBlank(message = "Full name is required.")
    @Size(max = 120, message = "Full name must not exceed 120 characters.")
    private String fullName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 150, message = "Email must not exceed 150 characters.")
    private String email;

    @NotBlank(message = "Password is required.")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters long.")
    private String password;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be exactly 10 digits.")
    private String phoneNumber;

    @NotBlank(message = "Course is required.")
    @Size(max = 120, message = "Course must not exceed 120 characters.")
    private String course;

    @NotBlank(message = "College name is required.")
    @Size(max = 180, message = "College name must not exceed 180 characters.")
    private String collegeName;

    @NotNull(message = "Annual family income is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Annual family income cannot be negative.")
    private Double annualFamilyIncome;

    @NotNull(message = "Academic percentage is required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Academic percentage must be between 0 and 100.")
    @DecimalMax(value = "100.0", inclusive = true, message = "Academic percentage must be between 0 and 100.")
    private Double academicPercentage;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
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

    public Double getAnnualFamilyIncome() {
        return annualFamilyIncome;
    }

    public void setAnnualFamilyIncome(Double annualFamilyIncome) {
        this.annualFamilyIncome = annualFamilyIncome;
    }

    public Double getAcademicPercentage() {
        return academicPercentage;
    }

    public void setAcademicPercentage(Double academicPercentage) {
        this.academicPercentage = academicPercentage;
    }
}
