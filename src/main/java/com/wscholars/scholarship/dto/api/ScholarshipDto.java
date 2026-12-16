package com.wscholars.scholarship.dto.api;

import com.wscholars.scholarship.entity.Scholarship;

/**
 * JSON DTO representing a scholarship scheme (with optional student-specific eligibility metadata).
 */
public record ScholarshipDto(
        Long id,
        String scholarshipCode,
        String scholarshipName,
        String description,
        double amount,
        double minimumPercentage,
        double maxFamilyIncome,
        String eligibilityCriteria,
        Boolean eligible,
        String ineligibilityReason,
        Boolean alreadyApplied,
        String applicationCode,
        String applicationStatus
) {
    public static ScholarshipDto fromPublic(Scholarship sch) {
        return new ScholarshipDto(
                sch.getId(),
                sch.getScholarshipCode(),
                sch.getScholarshipName(),
                sch.getDescription(),
                sch.getAmount(),
                sch.getMinimumPercentage(),
                sch.getMaxFamilyIncome(),
                sch.getEligibilityCriteria(),
                null,
                null,
                null,
                null,
                null
        );
    }
}
