package com.wscholars.scholarship.service;

import com.wscholars.scholarship.dto.ReportSummaryDto;
import com.wscholars.scholarship.dto.ScholarshipStatsDto;
import com.wscholars.scholarship.entity.Application;
import com.wscholars.scholarship.entity.ApplicationStatus;
import com.wscholars.scholarship.entity.Scholarship;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.exception.ScholarshipException;
import com.wscholars.scholarship.repository.ApplicationRepository;
import com.wscholars.scholarship.repository.ScholarshipRepository;
import com.wscholars.scholarship.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Service handling scholarship applications, duplicate prevention,
 * admin approvals/rejections, and analytical reports.
 */
@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final ScholarshipRepository scholarshipRepository;

    public ApplicationService(ApplicationRepository applicationRepository,
                              StudentRepository studentRepository,
                              ScholarshipRepository scholarshipRepository) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.scholarshipRepository = scholarshipRepository;
    }

    public Application applyForScholarship(Long userId, Long scholarshipId) {
        Student student = studentRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ScholarshipException("Student profile not found."));
        Scholarship scholarship = scholarshipRepository.findById(scholarshipId)
                .orElseThrow(() -> new ScholarshipException("Selected scholarship does not exist."));

        if (applicationRepository.existsByStudentIdAndScholarshipId(student.getId(), scholarship.getId())) {
            throw new ScholarshipException("Duplicate application rejected: You have already applied for '"
                    + scholarship.getScholarshipName() + "' (" + scholarship.getScholarshipCode() + ").");
        }

        if (!scholarship.isEligible(student)) {
            throw new ScholarshipException("Application rejected - Not eligible for '"
                    + scholarship.getScholarshipName() + "'. " + scholarship.getIneligibilityReason(student));
        }

        Application application = new Application(
                generateNextApplicationCode(),
                student,
                scholarship
        );
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicationsForStudentUser(Long userId) {
        Student student = studentRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ScholarshipException("Student profile not found."));
        return applicationRepository.findByStudentIdWithDetails(student.getId());
    }

    @Transactional(readOnly = true)
    public Map<Long, Application> getApplicationMapByScholarshipForUser(Long userId) {
        List<Application> apps = getApplicationsForStudentUser(userId);
        Map<Long, Application> map = new HashMap<>();
        for (Application app : apps) {
            map.put(app.getScholarship().getId(), app);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public List<Application> getAllApplications() {
        return applicationRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicationsByStatus(ApplicationStatus status) {
        if (status == null) {
            return getAllApplications();
        }
        return applicationRepository.findByStatusWithDetails(status);
    }

    public Application approveApplication(Long applicationId) {
        return approveApplication(applicationId, "Approved after verifying eligibility and documents.");
    }

    public Application approveApplication(Long applicationId, String remarks) {
        Application app = applicationRepository.findByIdWithDetails(applicationId)
                .orElseThrow(() -> new ScholarshipException("Application not found with ID: " + applicationId));

        if (app.getStatus() != ApplicationStatus.PENDING) {
            throw new ScholarshipException("Application " + app.getApplicationCode()
                    + " is already " + app.getStatus() + " and cannot be modified.");
        }

        String finalRemarks = (remarks == null || remarks.trim().isEmpty())
                ? "Approved after verifying eligibility criteria."
                : remarks.trim();

        app.setStatus(ApplicationStatus.APPROVED);
        app.setAdminRemarks(finalRemarks);
        return applicationRepository.save(app);
    }

    public Application rejectApplication(Long applicationId) {
        return rejectApplication(applicationId, "Rejected by administrator due to unmet review criteria.");
    }

    public Application rejectApplication(Long applicationId, String remarks) {
        if (remarks == null || remarks.trim().isEmpty()) {
            throw new ScholarshipException("Rejection remarks are required so the student knows the reason.");
        }

        Application app = applicationRepository.findByIdWithDetails(applicationId)
                .orElseThrow(() -> new ScholarshipException("Application not found with ID: " + applicationId));

        if (app.getStatus() != ApplicationStatus.PENDING) {
            throw new ScholarshipException("Application " + app.getApplicationCode()
                    + " is already " + app.getStatus() + " and cannot be modified.");
        }

        app.setStatus(ApplicationStatus.REJECTED);
        app.setAdminRemarks(remarks.trim());
        return applicationRepository.save(app);
    }

    @Transactional(readOnly = true)
    public ReportSummaryDto generateReport() {
        List<Student> students = studentRepository.findAllWithUser();
        List<Scholarship> scholarships = scholarshipRepository.findAllByOrderByIdAsc();
        List<Application> applications = applicationRepository.findAllWithDetails();

        long pendingCount = 0;
        long approvedCount = 0;
        long rejectedCount = 0;
        double totalApprovedAmount = 0.0;

        for (Application app : applications) {
            if (app.getStatus() == ApplicationStatus.PENDING) {
                pendingCount++;
            } else if (app.getStatus() == ApplicationStatus.APPROVED) {
                approvedCount++;
                totalApprovedAmount += app.getScholarship().getAmount();
            } else if (app.getStatus() == ApplicationStatus.REJECTED) {
                rejectedCount++;
            }
        }

        double avgPercentage = 0.0;
        double avgIncome = 0.0;
        if (!students.isEmpty()) {
            double sumPct = 0.0;
            double sumInc = 0.0;
            for (Student st : students) {
                sumPct += st.getAcademicPercentage();
                sumInc += st.getAnnualFamilyIncome();
            }
            avgPercentage = sumPct / students.size();
            avgIncome = sumInc / students.size();
        }

        List<ScholarshipStatsDto> stats = new ArrayList<>();
        for (Scholarship sch : scholarships) {
            long sTotal = 0;
            long sPending = 0;
            long sApproved = 0;
            long sRejected = 0;
            for (Application app : applications) {
                if (app.getScholarship().getId().equals(sch.getId())) {
                    sTotal++;
                    if (app.getStatus() == ApplicationStatus.PENDING) {
                        sPending++;
                    } else if (app.getStatus() == ApplicationStatus.APPROVED) {
                        sApproved++;
                    } else if (app.getStatus() == ApplicationStatus.REJECTED) {
                        sRejected++;
                    }
                }
            }
            stats.add(new ScholarshipStatsDto(
                    sch.getScholarshipCode(),
                    sch.getScholarshipName(),
                    sch.getAmount(),
                    sTotal,
                    sPending,
                    sApproved,
                    sRejected,
                    sApproved * sch.getAmount()
            ));
        }

        return new ReportSummaryDto(
                students.size(),
                scholarships.size(),
                applications.size(),
                pendingCount,
                approvedCount,
                rejectedCount,
                totalApprovedAmount,
                avgPercentage,
                avgIncome,
                stats
        );
    }

    private String generateNextApplicationCode() {
        int max = 1000;
        for (Application app : applicationRepository.findAll()) {
            try {
                if (app.getApplicationCode() != null && app.getApplicationCode().startsWith("APP")) {
                    int num = Integer.parseInt(app.getApplicationCode().substring(3));
                    if (num > max) {
                        max = num;
                    }
                }
            } catch (NumberFormatException | IndexOutOfBoundsException ignored) {
            }
        }
        int next = max + 1;
        while (applicationRepository.existsByApplicationCodeIgnoreCase("APP" + next)) {
            next++;
        }
        return "APP" + next;
    }
}
