package com.wscholars.scholarship.repository;

import com.wscholars.scholarship.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student s JOIN FETCH s.user ORDER BY s.id ASC")
    List<Student> findAllWithUser();

    @Query("SELECT s FROM Student s JOIN FETCH s.user WHERE s.user.id = :userId")
    Optional<Student> findByUserIdWithUser(@Param("userId") Long userId);

    @Query("SELECT s FROM Student s JOIN FETCH s.user WHERE s.id = :id")
    Optional<Student> findByIdWithUser(@Param("id") Long id);

    @Query("SELECT s FROM Student s JOIN FETCH s.user u " +
           "WHERE LOWER(u.userCode) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(s.course) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "OR LOWER(s.collegeName) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "ORDER BY s.id ASC")
    List<Student> searchByKeyword(@Param("kw") String keyword);

    @Query("SELECT s FROM Student s JOIN FETCH s.user " +
           "WHERE s.academicPercentage >= :minPct AND s.annualFamilyIncome <= :maxIncome " +
           "ORDER BY s.academicPercentage DESC")
    List<Student> filterByCriteria(@Param("minPct") double minPct, @Param("maxIncome") double maxIncome);
}
