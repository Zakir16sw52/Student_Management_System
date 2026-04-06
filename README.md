# Student Management System

Spring Boot web project to automate student data onboarding, assessment entry, and interview tracking.

## Features
- Upload student Excel files (`.xlsx`/`.xls`) and import rows to database.
- Maintain student records (create, update, list).
- Capture performance data: attendance percentage, mid-term marks, final marks, project marks.
- Filter records by status and course.
- Interview workflow support (`APPLIED`, `INTERVIEW_SCHEDULED`, `SELECTED`, `REJECTED`).
- Update interview date/status per student from the UI.
- Export filtered records to Excel or PDF.

## Tech Stack
- Java 17
- Spring Boot 3 (Web, Thymeleaf, JPA)
- H2 database (file-based)
- Apache POI (Excel import/export)
- iText (PDF export)

## Run
```bash
mvn spring-boot:run
```

Open:
- App: `http://localhost:8080/students`
- H2 Console: `http://localhost:8080/h2-console`

## Expected Excel Template (column order)
1. Student Code
2. First Name
3. Last Name
4. Email (required)
5. Phone
6. Course
7. Grade
8. Remarks
9. Status
10. Attendance %
11. Mid Term Marks
12. Final Marks
13. Project Marks

> If a student with the same email already exists, their record is updated.
> If Student Code is blank, it is auto-generated.
