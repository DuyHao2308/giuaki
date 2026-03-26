package com.example.courseapp.controller;

import com.example.courseapp.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/enroll/{courseId}")
    public String enroll(@PathVariable Long courseId, RedirectAttributes redirectAttributes) {
        try {
            enrollmentService.enroll(courseId);
            redirectAttributes.addFlashAttribute("success", "Enroll successful!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/home";
    }

    @GetMapping("/my-courses")
    public String myCourses(Model model) {
        model.addAttribute("enrollments", enrollmentService.getMyCourses());
        return "my-courses";
    }
}