package com.wscholars.scholarship.service;

import com.wscholars.scholarship.dto.ScholarshipFormDto;
import com.wscholars.scholarship.entity.Scholarship;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.exception.ScholarshipException;
import com.wscholars.scholarship.repository.ScholarshipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service managing scholarship CRUD operations and student eligibility filtering.
 */
@Service
@Transactional
public class ScholarshipService {

    private final ScholarshipRepository scholarshipRepository;

    public ScholarshipService(ScholarshipRepository scholarshipRepository) {
        this.scholarshipRepository = scholarshipRepository;
    }

    @Transactional(readOnly = true)
    public List<Scholarship> getScholarships() {
        return scholarshipRepository.findAllByOrderByIdAsc();
    }

    /**
     * Overloaded method returning only scholarships the given student is eligible for.
     */
    @Transactional(readOnly = true)
    public List<Scholarship> getScholarships(Student eligibleFor) {
        List<Scholarship> all = getScholarships();
        if (eligibleFor == null) {
            return List.of();
        }
        List<Scholarship> result = new ArrayList<>();
        for (Scholarship sch : all) {
            if (sch.isEligible(eligibleFor)) {
                result.add(sch);
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public Scholarship getScholarshipById(Long id) {
        return scholarshipRepository.findById(id)
                .orElseThrow(() -> new ScholarshipException("Scholarship not found with ID: " + id));
    }

    public Scholarship addScholarship(ScholarshipFormDto dto) {
        String name = requireNonBlank(dto.getScholarshipName(), "Scholarship name");
        String description = requireNonBlank(dto.getDescription(), "Description");
        double amount = requireValidAmount(dto.getAmount());
        double minPct = requireValidPercentage(dto.getMinimumPercentage());
        double maxIncome = requireValidIncome(dto.getMaxFamilyIncome());
        String criteria = requireNonBlank(dto.getEligibilityCriteria(), "Eligibility criteria");

        if (scholarshipRepository.existsByScholarshipNameIgnoreCase(name)) {
            throw new ScholarshipException("A scholarship named '" + name + "' already exists.");
        }

        Scholarship scholarship = new Scholarship(
                generateNextScholarshipCode(),
                name,
                description,
                amount,
                minPct,
                maxIncome,
                criteria
        );
        return scholarshipRepository.save(scholarship);
    }

    public Scholarship updateScholarship(Long id, ScholarshipFormDto dto) {
        Scholarship existing = getScholarshipById(id);

        String name = requireNonBlank(dto.getScholarshipName(), "Scholarship name");
        String description = requireNonBlank(dto.getDescription(), "Description");
        double amount = requireValidAmount(dto.getAmount());
        double minPct = requireValidPercentage(dto.getMinimumPercentage());
        double maxIncome = requireValidIncome(dto.getMaxFamilyIncome());
        String criteria = requireNonBlank(dto.getEligibilityCriteria(), "Eligibility criteria");

        if (scholarshipRepository.existsByScholarshipNameIgnoreCaseAndIdNot(name, existing.getId())) {
            throw new ScholarshipException("Another scholarship named '" + name + "' already exists.");
        }

        existing.setScholarshipName(name);
        existing.setDescription(description);
        existing.setAmount(amount);
        existing.setMinimumPercentage(minPct);
        existing.setMaxFamilyIncome(maxIncome);
        existing.setEligibilityCriteria(criteria);

        return scholarshipRepository.save(existing);
    }

    public void deleteScholarship(Long id) {
        Scholarship existing = getScholarshipById(id);
        scholarshipRepository.delete(existing);
    }

    private String generateNextScholarshipCode() {
        int max = 100;
        for (Scholarship sch : scholarshipRepository.findAll()) {
            try {
                if (sch.getScholarshipCode() != null && sch.getScholarshipCode().startsWith("SCH")) {
                    int num = Integer.parseInt(sch.getScholarshipCode().substring(3));
                    if (num > max) {
                        max = num;
                    }
                }
            } catch (NumberFormatException | IndexOutOfBoundsException ignored) {
            }
        }
        int next = max + 1;
        while (scholarshipRepository.existsByScholarshipCodeIgnoreCase("SCH" + next)) {
            next++;
        }
        return "SCH" + next;
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ScholarshipException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private double requireValidAmount(Double amount) {
        if (amount == null || Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new ScholarshipException("Scholarship amount must be greater than 0.");
        }
        return amount;
    }

    private double requireValidPercentage(Double pct) {
        if (pct == null || Double.isNaN(pct) || Double.isInfinite(pct) || pct < 0.0 || pct > 100.0) {
            throw new ScholarshipException("Minimum academic percentage must be between 0 and 100.");
        }
        return pct;
    }

    private double requireValidIncome(Double income) {
        if (income == null || Double.isNaN(income) || Double.isInfinite(income) || income < 0.0) {
            throw new ScholarshipException("Maximum family income cannot be negative.");
        }
        return income;
    }
}
