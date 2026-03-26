package com.example.courseapp.service;

import com.example.courseapp.entity.Course;
import com.example.courseapp.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    public Page<Course> getAllCourses(int page, String keyword) {
        Pageable pageable = PageRequest.of(page, 5, Sort.by("id").descending());

        if (keyword != null && !keyword.trim().isEmpty()) {
            return courseRepository.findByNameContainingIgnoreCase(keyword, pageable);
        }

        return courseRepository.findAll(pageable);
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }

    public void save(Course course) {
        courseRepository.save(course);
    }

    public void delete(Long id) {
        courseRepository.deleteById(id);
    }
}