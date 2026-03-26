package com.example.courseapp.service;

import com.example.courseapp.entity.Course;
import com.example.courseapp.entity.Enrollment;
import com.example.courseapp.entity.Student;
import com.example.courseapp.repository.CourseRepository;
import com.example.courseapp.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final StudentService studentService;

    public void enroll(Long courseId) {
        Student student = studentService.getCurrentStudent();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new RuntimeException("You already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollDate(LocalDateTime.now());

        enrollmentRepository.save(enrollment);
    }

    public List<Enrollment> getMyCourses() {
        Student student = studentService.getCurrentStudent();
        return enrollmentRepository.findByStudent(student);
    }
}