package com.example.studentmanagement.util;

import com.example.studentmanagement.entity.Student;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.util.List;

public final class PdfHelper {

    private PdfHelper() {
    }

    public static byte[] exportStudents(List<Student> students) throws DocumentException {
        Document document = new Document();
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, outputStream);

        document.open();
        document.add(new Paragraph("Student Report", new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD)));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(10);
        table.setWidthPercentage(100);
        addHeader(table, "Code", "Name", "Email", "Course", "Status", "Attendance %", "Mid", "Final", "Project", "Interview Date");

        for (Student student : students) {
            table.addCell(value(student.getStudentCode()));
            table.addCell(value(student.getFullName()));
            table.addCell(value(student.getEmail()));
            table.addCell(value(student.getCourse()));
            table.addCell(student.getStatus() == null ? "" : student.getStatus().name());
            table.addCell(numberValue(student.getAttendancePercentage()));
            table.addCell(numberValue(student.getMidTermMarks()));
            table.addCell(numberValue(student.getFinalMarks()));
            table.addCell(numberValue(student.getProjectMarks()));
            table.addCell(student.getInterviewDate() == null ? "" : student.getInterviewDate().toString());
        }

        document.add(table);
        document.close();
        return outputStream.toByteArray();
    }

    private static void addHeader(PdfPTable table, String... headers) {
        for (String h : headers) {
            PdfPCell cell = new PdfPCell();
            cell.setPhrase(new Paragraph(h));
            table.addCell(cell);
        }
    }

    private static String value(String s) {
        return s == null ? "" : s;
    }

    private static String numberValue(Double n) {
        return n == null ? "" : String.valueOf(n);
    }
}
