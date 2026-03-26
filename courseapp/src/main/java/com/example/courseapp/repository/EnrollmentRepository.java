package com.example.courseapp.repository;

import com.example.courseapp.entity.Course;
import com.example.courseapp.entity.Enrollment;
import com.example.courseapp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudent(Student student);
    boolean existsByStudentAndCourse(Student student, Course course);
}