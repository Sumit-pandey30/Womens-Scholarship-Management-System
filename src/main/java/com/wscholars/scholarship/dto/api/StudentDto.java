package com.wscholars.scholarship.dto.api;

import com.wscholars.scholarship.entity.Student;

/**
 * JSON DTO exposing student details without leaking password hashes.
 */
public record StudentDto(
        Long id,
        String studentCode,
        String fullName,
        String email,
        String phoneNumber,
        String course,
        String collegeName,
        double annualFamilyIncome,
        double academicPercentage
) {
    public static StudentDto from(Student s) {
        return new StudentDto(
                s.getId(),
                s.getStudentCode(),
                s.getFullName(),
                s.getEmail(),
                s.getPhoneNumber(),
                s.getCourse(),
                s.getCollegeName(),
                s.getAnnualFamilyIncome(),
                s.getAcademicPercentage()
        );
    }
}
