package com.wscholars.scholarship.repository;

import com.wscholars.scholarship.entity.Scholarship;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScholarshipRepository extends JpaRepository<Scholarship, Long> {

    Optional<Scholarship> findByScholarshipCodeIgnoreCase(String scholarshipCode);

    boolean existsByScholarshipCodeIgnoreCase(String scholarshipCode);

    boolean existsByScholarshipNameIgnoreCase(String scholarshipName);

    boolean existsByScholarshipNameIgnoreCaseAndIdNot(String scholarshipName, Long id);

    List<Scholarship> findAllByOrderByIdAsc();
}
