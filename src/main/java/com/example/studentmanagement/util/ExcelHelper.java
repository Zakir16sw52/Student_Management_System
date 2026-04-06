package com.example.studentmanagement.util;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.StudentStatus;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public final class ExcelHelper {

    private ExcelHelper() {
    }

    public static byte[] exportStudents(List<Student> students) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Students");
            Row header = sheet.createRow(0);

            String[] columns = {
                    "ID", "Student Code", "First Name", "Last Name", "Email", "Phone", "Course", "Grade", "Status",
                    "Interview Date", "Attendance %", "Mid Term Marks", "Final Marks", "Project Marks", "Remarks"
            };
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            int rowIndex = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(student.getId() == null ? 0 : student.getId());
                row.createCell(1).setCellValue(nullSafe(student.getStudentCode()));
                row.createCell(2).setCellValue(nullSafe(student.getFirstName()));
                row.createCell(3).setCellValue(nullSafe(student.getLastName()));
                row.createCell(4).setCellValue(nullSafe(student.getEmail()));
                row.createCell(5).setCellValue(nullSafe(student.getPhone()));
                row.createCell(6).setCellValue(nullSafe(student.getCourse()));
                row.createCell(7).setCellValue(nullSafe(student.getGrade()));
                row.createCell(8).setCellValue(student.getStatus() == null ? StudentStatus.APPLIED.name() : student.getStatus().name());
                row.createCell(9).setCellValue(student.getInterviewDate() == null ? "" : student.getInterviewDate().toString());
                row.createCell(10).setCellValue(student.getAttendancePercentage() == null ? "" : student.getAttendancePercentage());
                row.createCell(11).setCellValue(student.getMidTermMarks() == null ? "" : student.getMidTermMarks());
                row.createCell(12).setCellValue(student.getFinalMarks() == null ? "" : student.getFinalMarks());
                row.createCell(13).setCellValue(student.getProjectMarks() == null ? "" : student.getProjectMarks());
                row.createCell(14).setCellValue(nullSafe(student.getRemarks()));
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
