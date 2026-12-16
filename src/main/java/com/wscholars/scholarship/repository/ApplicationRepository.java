package com.wscholars.scholarship.repository;

import com.wscholars.scholarship.entity.Application;
import com.wscholars.scholarship.entity.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Query("SELECT a FROM Application a JOIN FETCH a.student st JOIN FETCH st.user JOIN FETCH a.scholarship ORDER BY a.id DESC")
    List<Application> findAllWithDetails();

    @Query("SELECT a FROM Application a JOIN FETCH a.student st JOIN FETCH st.user JOIN FETCH a.scholarship " +
           "WHERE st.id = :studentId ORDER BY a.id DESC")
    List<Application> findByStudentIdWithDetails(@Param("studentId") Long studentId);

    @Query("SELECT a FROM Application a JOIN FETCH a.student st JOIN FETCH st.user JOIN FETCH a.scholarship " +
           "WHERE a.status = :status ORDER BY a.id DESC")
    List<Application> findByStatusWithDetails(@Param("status") ApplicationStatus status);

    @Query("SELECT a FROM Application a JOIN FETCH a.student st JOIN FETCH st.user JOIN FETCH a.scholarship " +
           "WHERE a.id = :id")
    Optional<Application> findByIdWithDetails(@Param("id") Long id);

    boolean existsByStudentIdAndScholarshipId(Long studentId, Long scholarshipId);

    boolean existsByApplicationCodeIgnoreCase(String applicationCode);
}
