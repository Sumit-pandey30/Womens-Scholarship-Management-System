package com.wscholars.scholarship.service;

import com.wscholars.scholarship.dto.StudentProfileUpdateDto;
import com.wscholars.scholarship.dto.StudentRegistrationDto;
import com.wscholars.scholarship.entity.Role;
import com.wscholars.scholarship.entity.Student;
import com.wscholars.scholarship.entity.User;
import com.wscholars.scholarship.exception.ScholarshipException;
import com.wscholars.scholarship.repository.StudentRepository;
import com.wscholars.scholarship.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Service handling student registration, profile updates, and student queries/searches.
 */
@Service
@Transactional
public class StudentService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(UserRepository userRepository,
                          StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Student registerStudent(StudentRegistrationDto dto) {
        String fullName = requireNonBlank(dto.getFullName(), "Full name");
        String email = requireValidEmail(dto.getEmail());
        String password = requireValidPassword(dto.getPassword());
        String phone = requireValidPhone(dto.getPhoneNumber());
        String course = requireNonBlank(dto.getCourse(), "Course");
        String college = requireNonBlank(dto.getCollegeName(), "College name");
        double income = requireValidIncome(dto.getAnnualFamilyIncome());
        double percentage = requireValidPercentage(dto.getAcademicPercentage());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ScholarshipException("Duplicate registration rejected: Email '" + email + "' is already registered.");
        }
        if (userRepository.existsByPhoneNumber(phone)) {
            throw new ScholarshipException("Duplicate registration rejected: Phone number '" + phone + "' is already registered.");
        }

        String studentCode = generateNextStudentCode();
        User user = new User(
                studentCode,
                fullName,
                email,
                passwordEncoder.encode(password),
                phone,
                Role.STUDENT
        );

        Student student = new Student(user, course, college, income, percentage);
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public Student getStudentByUserId(Long userId) {
        return studentRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ScholarshipException("Student profile not found for current user."));
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long studentId) {
        return studentRepository.findByIdWithUser(studentId)
                .orElseThrow(() -> new ScholarshipException("Student not found with ID: " + studentId));
    }

    public Student updateProfile(Long userId, StudentProfileUpdateDto dto) {
        Student student = getStudentByUserId(userId);
        User user = student.getUser();

        String fullName = requireNonBlank(dto.getFullName(), "Full name");
        String phone = requireValidPhone(dto.getPhoneNumber());
        String course = requireNonBlank(dto.getCourse(), "Course");
        String college = requireNonBlank(dto.getCollegeName(), "College name");
        double income = requireValidIncome(dto.getAnnualFamilyIncome());
        double percentage = requireValidPercentage(dto.getAcademicPercentage());

        if (userRepository.existsByPhoneNumberAndIdNot(phone, user.getId())) {
            throw new ScholarshipException("Phone number '" + phone + "' is already registered to another user.");
        }

        if (dto.getNewPassword() != null && !dto.getNewPassword().trim().isEmpty()) {
            String validPwd = requireValidPassword(dto.getNewPassword());
            user.setPassword(passwordEncoder.encode(validPwd));
        }

        user.setFullName(fullName);
        user.setPhoneNumber(phone);
        student.setCourse(course);
        student.setCollegeName(college);
        student.setAnnualFamilyIncome(income);
        student.setAcademicPercentage(percentage);

        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAllWithUser();
    }

    /**
     * Searches students by code, name, email, course, or college.
     */
    @Transactional(readOnly = true)
    public List<Student> searchStudents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStudents();
        }
        return studentRepository.searchByKeyword(keyword.trim());
    }

    /**
     * Overloaded search: filters students by minimum percentage and maximum family income.
     */
    @Transactional(readOnly = true)
    public List<Student> searchStudents(double minPercentage, double maxIncome) {
        double validPct = requireValidPercentage(minPercentage);
        double validInc = requireValidIncome(maxIncome);
        return studentRepository.filterByCriteria(validPct, validInc);
    }

    private String generateNextStudentCode() {
        int max = 1000;
        for (User u : userRepository.findByUserCodeStartingWith("STU")) {
            try {
                int num = Integer.parseInt(u.getUserCode().substring(3));
                if (num > max) {
                    max = num;
                }
            } catch (NumberFormatException | IndexOutOfBoundsException ignored) {
            }
        }
        int next = max + 1;
        while (userRepository.existsByUserCodeIgnoreCase("STU" + next)) {
            next++;
        }
        return "STU" + next;
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ScholarshipException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private String requireValidEmail(String email) {
        String trimmed = requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
            throw new ScholarshipException("Invalid email format.");
        }
        return trimmed.toLowerCase();
    }

    private String requireValidPhone(String phone) {
        String trimmed = requireNonBlank(phone, "Phone number");
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            throw new ScholarshipException("Phone number must be exactly 10 digits.");
        }
        return trimmed;
    }

    private String requireValidPassword(String password) {
        if (password == null || password.length() < 6) {
            throw new ScholarshipException("Password must be at least 6 characters long.");
        }
        return password;
    }

    private double requireValidIncome(Double income) {
        if (income == null || Double.isNaN(income) || Double.isInfinite(income) || income < 0) {
            throw new ScholarshipException("Annual family income cannot be negative.");
        }
        return income;
    }

    private double requireValidPercentage(Double percentage) {
        if (percentage == null || Double.isNaN(percentage) || Double.isInfinite(percentage)
                || percentage < 0.0 || percentage > 100.0) {
            throw new ScholarshipException("Academic percentage must be between 0 and 100.");
        }
        return percentage;
    }
}
