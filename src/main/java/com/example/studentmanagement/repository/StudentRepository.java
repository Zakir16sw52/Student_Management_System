package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.entity.StudentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    Optional<Student> findByStudentCode(String studentCode);
    List<Student> findByStatus(StudentStatus status);
    List<Student> findByCourseIgnoreCase(String course);
    List<Student> findByStatusAndCourseIgnoreCase(StudentStatus status, String course);
}
