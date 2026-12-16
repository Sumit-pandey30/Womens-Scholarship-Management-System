# Women's Scholarship Management System (Spring Boot Web Portal)

A complete **Spring Boot 3 + Spring Security + Spring Data JPA + MySQL + Thymeleaf + Bootstrap 5** web application converted from the Core Java OOP console project for a B.Tech 3rd-year CSE mini project.

---

## 1. Key Features

### Student Portal (`/student/**`)
- **Registration & Login:** Self-registration with server-side validation, duplicate email/phone protection, BCrypt password hashing, and login via Email or Student ID (`STU1001`).
- **Student Dashboard:** Overview cards for eligible schemes, pending/approved/rejected counts, and recent applications.
- **Profile Management:** View and update name, phone, course, college, annual family income, academic percentage, and optional password change.
- **Browse Scholarships:** View all schemes or filter to *Eligible For Me*, with real-time eligibility badges and ineligibility reasons.
- **Eligibility Checker & Simulator:** Test current profile eligibility or simulate hypothetical percentage/income values.
- **Apply Online:** One-click scholarship application with server-side eligibility checks and duplicate application prevention.
- **Application Status Tracking:** View application ID, scholarship, amount, submission date, status (`PENDING` / `APPROVED` / `REJECTED`), and admin remarks.

### Admin Portal (`/admin/**`)
- **Secure Admin Login:** Role-protected login at `/admin/login` using BCrypt and `ROLE_ADMIN`.
- **Admin Dashboard:** Real-time KPI summary cards and pending applications quick-review queue.
- **Manage & Search Students:** Keyword search (ID, name, email, course, college) and percentage/income range filters.
- **Scholarship Management:** Add, edit, and delete scholarship schemes with full validation.
- **Application Review:** Filter applications (`ALL`, `PENDING`, `APPROVED`, `REJECTED`), inspect student marks/income, and approve or reject with remarks.
- **Analytical Reports:** Live database summary report showing student averages, total approved grant disbursements, and scholarship-wise breakdown with print support.

---

## 2. Technology Stack

- **Java:** JDK 17+ (verified with JDK 24 targeting `--release 17`)
- **Framework:** Spring Boot 3.5.4 (Spring MVC, Embedded Tomcat on port `8080`)
- **Security:** Spring Security 6 + `BCryptPasswordEncoder`
- **Persistence:** Spring Data JPA / Hibernate + MySQL 8.0 (`womens_scholarship_db`)
- **Frontend:** Thymeleaf, Bootstrap 5.3, Bootstrap Icons, HTML5, CSS3, JavaScript
- **Build Tool:** Apache Maven (with Maven Wrapper `mvnw.cmd`)

---

## 3. Project Structure

```text
Women's scholarship management system/
├── pom.xml
├── mvnw / mvnw.cmd
├── database/
│   └── setup.sql
└── src/
    ├── main/
    │   ├── java/com/wscholars/scholarship/
    │   │   ├── ScholarshipManagementApplication.java
    │   │   ├── config/
    │   │   │   ├── CustomUserDetails.java
    │   │   │   ├── CustomUserDetailsService.java
    │   │   │   ├── DataSeeder.java
    │   │   │   └── SecurityConfig.java
    │   │   ├── controller/
    │   │   │   ├── AdminController.java
    │   │   │   ├── AuthController.java
    │   │   │   └── StudentController.java
    │   │   ├── dto/
    │   │   │   ├── ReportSummaryDto.java
    │   │   │   ├── ScholarshipFormDto.java
    │   │   │   ├── ScholarshipStatsDto.java
    │   │   │   ├── StudentProfileUpdateDto.java
    │   │   │   └── StudentRegistrationDto.java
    │   │   ├── entity/
    │   │   │   ├── Application.java
    │   │   │   ├── ApplicationStatus.java
    │   │   │   ├── Role.java
    │   │   │   ├── Scholarship.java
    │   │   │   ├── Student.java
    │   │   │   └── User.java
    │   │   ├── exception/
    │   │   │   ├── GlobalExceptionHandler.java
    │   │   │   └── ScholarshipException.java
    │   │   ├── repository/
    │   │   │   ├── ApplicationRepository.java
    │   │   │   ├── ScholarshipRepository.java
    │   │   │   ├── StudentRepository.java
    │   │   │   └── UserRepository.java
    │   │   └── service/
    │   │       ├── ApplicationService.java
    │   │       ├── ScholarshipService.java
    │   │       └── StudentService.java
    │   └── resources/
    │       ├── application.properties
    │       ├── application.properties.example
    │       ├── static/css/styles.css
    │       ├── static/js/app.js
    │       └── templates/
    │           ├── fragments/layout.html
    │           ├── admin/ (dashboard, students, scholarships, scholarship-form, applications, reports)
    │           ├── student/ (dashboard, profile, scholarships, eligibility, applications)
    │           ├── index.html, login.html, register.html, error.html, access-denied.html
    └── test/
        ├── java/com/wscholars/scholarship/ScholarshipPortalIntegrationTest.java
        └── resources/application-test.properties
```

---

## 4. Database Configuration (MySQL)

1. Ensure MySQL 8.0 (`MySQL80`) is running on `localhost:3306`.
2. Create the database (optional—`application.properties` also includes `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE IF NOT EXISTS womens_scholarship_db;
   ```
   Or execute [database/setup.sql](database/setup.sql).
3. Configure environment variables in PowerShell before running:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
   $env:DB_HOST = "localhost"
   $env:DB_PORT = "3306"
   $env:DB_NAME = "womens_scholarship_db"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "<your_mysql_password>"
   $env:SERVER_PORT = "8080"
   ```
   See [application.properties.example](src/main/resources/application.properties.example) for the full template.

---

## 5. Step-by-Step VS Code Instructions

1. Open `E:\Women's scholarship management system` in **Visual Studio Code**.
2. Install **Extension Pack for Java** and **Spring Boot Extension Pack** (optional, helpful for Spring Boot Dashboard).
3. Confirm JDK 17+ is selected: Press `Ctrl+Shift+P` -> **`Java: Configure Java Runtime`** -> select `C:\Program Files\Java\jdk-24`.
4. Open the **VS Code Integrated Terminal** (PowerShell) and set your MySQL environment variables (`DB_USERNAME`, `DB_PASSWORD`).
5. Start the application using the exact command below, then open **http://localhost:8080** in your browser.

---

## 6. Exact Commands to Build, Test, and Start Server

```powershell
# 1. Set Java Home and MySQL credentials
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "<your_mysql_password>"

# 2. Run automated integration tests (uses H2 MySQL compatibility mode)
.\mvnw.cmd test

# 3. Build runnable Spring Boot JAR
.\mvnw.cmd clean package

# 4. Start embedded Tomcat server on http://localhost:8080
.\mvnw.cmd spring-boot:run
```

*(Alternatively, run the packaged JAR directly: `java -jar target\womens-scholarship-management-1.0.0.jar`)*

---

## 7. Default Demo Accounts (Seeded Automatically)

- **Admin Portal (`/admin/login`):**
  - Email / ID: `admin@wscholars.org` or `ADM101`
  - Password: `Admin@123`
- **Sample Students (`/login`):**
  - `priya.verma@example.com` (`STU1001`) / `Priya@123`
  - `ananya.nair@example.com` (`STU1002`) / `Ananya@123`
