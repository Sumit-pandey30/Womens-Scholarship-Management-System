package com.wscholars.scholarship.config;

import com.wscholars.scholarship.entity.*;
import com.wscholars.scholarship.repository.ApplicationRepository;
import com.wscholars.scholarship.repository.ScholarshipRepository;
import com.wscholars.scholarship.repository.StudentRepository;
import com.wscholars.scholarship.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Seeds initial Admin, Women's Scholarships, Sample Students, and Sample Applications
 * on first startup if the database is empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ScholarshipRepository scholarshipRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      StudentRepository studentRepository,
                      ScholarshipRepository scholarshipRepository,
                      ApplicationRepository applicationRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.scholarshipRepository = scholarshipRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0 && scholarshipRepository.count() == 0) {
            seedUsersAndStudents();
            seedScholarshipsAndApplications();
        } else if (userRepository.findByEmailIgnoreCase("admin@wscholars.org").isEmpty()) {
            User admin = createDefaultAdmin();
            userRepository.save(admin);
        }
    }

    private User createDefaultAdmin() {
        User admin = new User(
                "ADM101",
                "Dr. Meera Sharma",
                "admin@wscholars.org",
                passwordEncoder.encode("Admin@123"),
                "9876543210",
                Role.ADMIN
        );
        admin.setDepartment("Women Empowerment & Welfare Cell");
        admin.setDesignation("Chief Scholarship Officer");
        return admin;
    }

    private void seedUsersAndStudents() {
        userRepository.save(createDefaultAdmin());

        User u1 = new User(
                "STU1001",
                "Priya Verma",
                "priya.verma@example.com",
                passwordEncoder.encode("Priya@123"),
                "9811122233",
                Role.STUDENT
        );
        Student s1 = new Student(u1, "B.Tech CSE", "National Institute of Engineering", 240000.00, 84.5);
        studentRepository.save(s1);

        User u2 = new User(
                "STU1002",
                "Ananya Nair",
                "ananya.nair@example.com",
                passwordEncoder.encode("Ananya@123"),
                "9822233344",
                Role.STUDENT
        );
        Student s2 = new Student(u2, "B.Sc Computer Science", "St. Xavier Women's College", 180000.00, 72.0);
        studentRepository.save(s2);
    }

    private void seedScholarshipsAndApplications() {
        Scholarship sch1 = scholarshipRepository.save(new Scholarship(
                "SCH101",
                "Pragati Women STEM Scholarship",
                "Financial support for female students pursuing B.Tech/BE or STEM degrees.",
                50000.00,
                75.0,
                500000.00,
                "Female student in technical/STEM degree, >= 75% marks, annual income <= Rs. 5,00,000"
        ));
        Scholarship sch2 = scholarshipRepository.save(new Scholarship(
                "SCH102",
                "Savitribai Phule Merit-cum-Means Grant",
                "Supports meritorious women students from economically weaker backgrounds.",
                35000.00,
                70.0,
                300000.00,
                "Female student in any UG/PG course, >= 70% marks, annual income <= Rs. 3,00,000"
        ));
        scholarshipRepository.save(new Scholarship(
                "SCH103",
                "Udaan Single Girl Child Fellowship",
                "Encourages higher education among single girl children across India.",
                40000.00,
                65.0,
                600000.00,
                "Single girl child in recognized college, >= 65% marks, annual income <= Rs. 6,00,000"
        ));
        scholarshipRepository.save(new Scholarship(
                "SCH104",
                "Kalpana Chawla Excellence Award",
                "High-merit scholarship for top-performing women scholars in higher education.",
                75000.00,
                88.0,
                800000.00,
                "Meritorious female student with >= 88% marks and annual income <= Rs. 8,00,000"
        ));
        scholarshipRepository.save(new Scholarship(
                "SCH105",
                "Saksham Rural & EWS Girls Scheme",
                "Tuition and hostel assistance for female students from low-income families.",
                30000.00,
                60.0,
                200000.00,
                "Female student with >= 60% marks and annual income <= Rs. 2,00,000"
        ));

        Student s1 = studentRepository.findAllWithUser().stream()
                .filter(s -> "STU1001".equals(s.getStudentCode()))
                .findFirst().orElse(null);
        Student s2 = studentRepository.findAllWithUser().stream()
                .filter(s -> "STU1002".equals(s.getStudentCode()))
                .findFirst().orElse(null);

        if (s1 != null) {
            applicationRepository.save(new Application(
                    "APP1001", s1, sch1, LocalDate.now().minusDays(2),
                    ApplicationStatus.PENDING, "Application submitted. Pending admin review."
            ));
        }
        if (s2 != null) {
            applicationRepository.save(new Application(
                    "APP1002", s2, sch2, LocalDate.now().minusDays(1),
                    ApplicationStatus.PENDING, "Application submitted. Pending admin review."
            ));
        }
    }
}
