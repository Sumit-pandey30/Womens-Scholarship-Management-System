package com.wscholars.scholarship.dto;

import java.util.List;

/**
 * Aggregated analytical summary for the Admin Reports page.
 */
public class ReportSummaryDto {
    private final long totalStudents;
    private final long totalScholarships;
    private final long totalApplications;
    private final long pendingCount;
    private final long approvedCount;
    private final long rejectedCount;
    private final double totalApprovedAmount;
    private final double averagePercentage;
    private final double averageFamilyIncome;
    private final List<ScholarshipStatsDto> scholarshipStats;

    public ReportSummaryDto(long totalStudents, long totalScholarships, long totalApplications,
                            long pendingCount, long approvedCount, long rejectedCount,
                            double totalApprovedAmount, double averagePercentage,
                            double averageFamilyIncome, List<ScholarshipStatsDto> scholarshipStats) {
        this.totalStudents = totalStudents;
        this.totalScholarships = totalScholarships;
        this.totalApplications = totalApplications;
        this.pendingCount = pendingCount;
        this.approvedCount = approvedCount;
        this.rejectedCount = rejectedCount;
        this.totalApprovedAmount = totalApprovedAmount;
        this.averagePercentage = averagePercentage;
        this.averageFamilyIncome = averageFamilyIncome;
        this.scholarshipStats = scholarshipStats;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getTotalScholarships() {
        return totalScholarships;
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

    public double getTotalApprovedAmount() {
        return totalApprovedAmount;
    }

    public double getAveragePercentage() {
        return averagePercentage;
    }

    public double getAverageFamilyIncome() {
        return averageFamilyIncome;
    }

    public List<ScholarshipStatsDto> getScholarshipStats() {
        return scholarshipStats;
    }
}
