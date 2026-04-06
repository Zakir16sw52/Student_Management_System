package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.StudentStatus;
import com.example.studentmanagement.service.StudentService;
import com.itextpdf.text.DocumentException;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String listStudents(@RequestParam(required = false) StudentStatus status,
                               @RequestParam(required = false) String course,
                               Model model) {
        List<Student> students = studentService.filterStudents(status, course);
        model.addAttribute("students", students);
        model.addAttribute("statuses", StudentStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCourse", course);
        return "students";
    }

    @GetMapping("/upload")
    public String uploadPage() {
        return "upload";
    }

    @PostMapping("/upload")
    public String uploadExcel(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please choose an Excel file.");
            return "redirect:/students/upload";
        }

        try {
            studentService.importFromExcel(file);
            redirectAttributes.addFlashAttribute("success", "File uploaded successfully and records saved.");
        } catch (IOException ex) {
            redirectAttributes.addFlashAttribute("error", "Could not import file: " + ex.getMessage());
        }

        return "redirect:/students";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("statuses", StudentStatus.values());
        return "student-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return studentService.getStudentById(id).map(student -> {
            model.addAttribute("student", student);
            model.addAttribute("statuses", StudentStatus.values());
            return "student-form";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("error", "Student not found.");
            return "redirect:/students";
        });
    }

    @PostMapping("/save")
    public String saveStudent(@ModelAttribute Student student, RedirectAttributes redirectAttributes) {
        studentService.saveStudent(student);
        redirectAttributes.addFlashAttribute("success", "Student record saved.");
        return "redirect:/students";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam StudentStatus status,
                               @RequestParam(required = false) LocalDate interviewDate,
                               @RequestParam(required = false) String remarks,
                               RedirectAttributes redirectAttributes) {
        try {
            studentService.updateStatus(id, status, interviewDate, remarks);
            redirectAttributes.addFlashAttribute("success", "Student status updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/students";
    }

    @PostMapping("/{id}/performance")
    public String updatePerformance(@PathVariable Long id,
                                    @RequestParam(required = false) Double attendancePercentage,
                                    @RequestParam(required = false) Double midTermMarks,
                                    @RequestParam(required = false) Double finalMarks,
                                    @RequestParam(required = false) Double projectMarks,
                                    RedirectAttributes redirectAttributes) {
        try {
            studentService.updatePerformance(id, attendancePercentage, midTermMarks, finalMarks, projectMarks);
            redirectAttributes.addFlashAttribute("success", "Attendance and marks updated.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/students";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportStudents(@RequestParam(defaultValue = "excel") String format,
                                                 @RequestParam(required = false) StudentStatus status,
                                                 @RequestParam(required = false) String course) throws IOException, DocumentException {
        List<Student> students = studentService.filterStudents(status, course);

        if ("pdf".equalsIgnoreCase(format)) {
            byte[] bytes = studentService.exportToPdf(students);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("students.pdf").build().toString())
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(bytes);
        }

        byte[] bytes = studentService.exportToExcel(students);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("students.xlsx").build().toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }
}
