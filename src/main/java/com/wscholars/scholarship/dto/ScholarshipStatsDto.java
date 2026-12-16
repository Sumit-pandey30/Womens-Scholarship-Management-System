package com.wscholars.scholarship.dto;

/**
 * Per-scholarship application statistics row for Admin Reports.
 */
public class ScholarshipStatsDto {
    private final String scholarshipCode;
    private final String scholarshipName;
    private final double awardAmount;
    private final long totalApplications;
    private final long pendingCount;
    private final long approvedCount;
    private final long rejectedCount;
    private final double approvedDisbursement;

    public ScholarshipStatsDto(String scholarshipCode, String scholarshipName, double awardAmount,
                               long totalApplications, long pendingCount, long approvedCount,
                               long rejectedCount, double approvedDisbursement) {
        this.scholarshipCode = scholarshipCode;
        this.scholarshipName = scholarshipName;
        this.awardAmount = awardAmount;
        this.totalApplications = totalApplications;
        this.pendingCount = pendingCount;
        this.approvedCount = approvedCount;
        this.rejectedCount = rejectedCount;
        this.approvedDisbursement = approvedDisbursement;
    }

    public String getScholarshipCode() {
        return scholarshipCode;
    }

    public String getScholarshipName() {
        return scholarshipName;
    }

    public double getAwardAmount() {
        return awardAmount;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public long getPendingCount() {
        return pendingCount;
    }

    public long getApprovedCount() {
        return approvedCount;
    }

    public long getRejectedCount() {
        return rejectedCount;
    }

    public double getApprovedDisbursement() {
        return approvedDisbursement;
    }
}
