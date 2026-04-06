package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.StudentStatus;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.util.ExcelHelper;
import com.example.studentmanagement.util.PdfHelper;
import com.itextpdf.text.DocumentException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    public Student saveStudent(Student student) {
        if (student.getStudentCode() == null || student.getStudentCode().isBlank()) {
            student.setStudentCode(generateStudentCode());
        }
        if (student.getStatus() == null) {
            student.setStatus(StudentStatus.APPLIED);
        }
        return studentRepository.save(student);
    }

    public void importFromExcel(MultipartFile file) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();
            List<Student> students = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) {
                    continue;
                }

                String email = formatter.formatCellValue(row.getCell(3)).trim();
                if (email.isBlank()) {
                    continue;
                }

                Student student = studentRepository.findByEmail(email).orElseGet(Student::new);
                student.setStudentCode(getValue(row, 0, formatter, student.getStudentCode()));
                if (student.getStudentCode() == null || student.getStudentCode().isBlank()) {
                    student.setStudentCode(generateStudentCode());
                }
                student.setFirstName(getValue(row, 1, formatter, null));
                student.setLastName(getValue(row, 2, formatter, null));
                student.setEmail(email);
                student.setPhone(getValue(row, 4, formatter, null));
                student.setCourse(getValue(row, 5, formatter, null));
                student.setGrade(getValue(row, 6, formatter, null));
                student.setRemarks(getValue(row, 7, formatter, null));

                String status = getValue(row, 8, formatter, "APPLIED");
                student.setStatus(parseStatus(status));

                student.setAttendancePercentage(parseDouble(getValue(row, 9, formatter, null)));
                student.setMidTermMarks(parseDouble(getValue(row, 10, formatter, null)));
                student.setFinalMarks(parseDouble(getValue(row, 11, formatter, null)));
                student.setProjectMarks(parseDouble(getValue(row, 12, formatter, null)));

                students.add(student);
            }
            studentRepository.saveAll(students);
        }
    }

    public List<Student> filterStudents(StudentStatus status, String course) {
        List<Student> students;
        if (status != null && course != null && !course.isBlank()) {
            students = studentRepository.findByStatusAndCourseIgnoreCase(status, course);
        } else if (status != null) {
            students = studentRepository.findByStatus(status);
        } else if (course != null && !course.isBlank()) {
            students = studentRepository.findByCourseIgnoreCase(course);
        } else {
            students = studentRepository.findAll();
        }

        return students.stream()
                .sorted((a, b) -> safe(a.getFirstName()).compareToIgnoreCase(safe(b.getFirstName())))
                .collect(Collectors.toList());
    }

    public Student updateStatus(Long id, StudentStatus status, LocalDate interviewDate, String remarks) {
        Student student = studentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        student.setStatus(status);
        if (interviewDate != null) {
            student.setInterviewDate(interviewDate);
        }
        if (remarks != null) {
            student.setRemarks(remarks);
        }
        return studentRepository.save(student);
    }

    public Student updatePerformance(Long id, Double attendancePercentage, Double midTermMarks, Double finalMarks, Double projectMarks) {
        Student student = studentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Student not found"));
        student.setAttendancePercentage(attendancePercentage);
        student.setMidTermMarks(midTermMarks);
        student.setFinalMarks(finalMarks);
        student.setProjectMarks(projectMarks);
        return studentRepository.save(student);
    }

    public byte[] exportToExcel(List<Student> students) throws IOException {
        return ExcelHelper.exportStudents(students);
    }

    public byte[] exportToPdf(List<Student> students) throws DocumentException {
        return PdfHelper.exportStudents(students);
    }

    private String getValue(Row row, int cellIndex, DataFormatter formatter, String defaultValue) {
        Cell cell = row.getCell(cellIndex);
        String value = cell == null ? "" : formatter.formatCellValue(cell).trim();
        return value.isBlank() ? defaultValue : value;
    }

    private String generateStudentCode() {
        return "STD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private StudentStatus parseStatus(String input) {
        if (input == null || input.isBlank()) {
            return StudentStatus.APPLIED;
        }
        try {
            return StudentStatus.valueOf(input.trim().toUpperCase().replace(' ', '_'));
        } catch (IllegalArgumentException ex) {
            return StudentStatus.APPLIED;
        }
    }
}
