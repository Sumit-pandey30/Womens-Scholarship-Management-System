package com.wscholars.scholarship.dto.api;

import com.wscholars.scholarship.entity.Application;
import com.wscholars.scholarship.entity.ApplicationStatus;

import java.time.LocalDate;

/**
 * JSON DTO representing a scholarship application with nested student and scholarship summaries.
 */
public record ApplicationDto(
        Long id,
        String applicationCode,
        LocalDate applicationDate,
        ApplicationStatus status,
        String adminRemarks,
        Long studentId,
        String studentCode,
        String studentName,
        String studentCourse,
        double studentPercentage,
        double studentIncome,
        Long scholarshipId,
        String scholarshipCode,
        String scholarshipName,
        double scholarshipAmount,
        boolean currentlyEligible
) {
    public static ApplicationDto from(Application app) {
        return new ApplicationDto(
                app.getId(),
                app.getApplicationCode(),
                app.getApplicationDate(),
                app.getStatus(),
                app.getAdminRemarks(),
                app.getStudent().getId(),
                app.getStudent().getStudentCode(),
                app.getStudent().getFullName(),
                app.getStudent().getCourse(),
                app.getStudent().getAcademicPercentage(),
                app.getStudent().getAnnualFamilyIncome(),
                app.getScholarship().getId(),
                app.getScholarship().getScholarshipCode(),
                app.getScholarship().getScholarshipName(),
                app.getScholarship().getAmount(),
                app.getScholarship().isEligible(app.getStudent())
        );
    }
}
