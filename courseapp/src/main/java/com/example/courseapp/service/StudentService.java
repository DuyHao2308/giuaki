package com.example.courseapp.service;

import com.example.courseapp.entity.Role;
import com.example.courseapp.entity.Student;
import com.example.courseapp.repository.RoleRepository;
import com.example.courseapp.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public void registerStudent(String username, String password, String email) {
        if (studentRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        if (studentRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        Student student = new Student();
        student.setUsername(username);
        student.setPassword(passwordEncoder.encode(password));
        student.setEmail(email);

        Role role = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new RuntimeException("Role STUDENT not found"));

        student.getRoles().add(role);
        studentRepository.save(student);
    }

    public Student getCurrentStudent() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();

        if (principal instanceof OAuth2User oAuth2User) {
            String email = oAuth2User.getAttribute("email");
            return studentRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Student not found with email: " + email));
        }

        if (principal instanceof UserDetails userDetails) {
            return studentRepository.findByUsername(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("Student not found with username: " + userDetails.getUsername()));
        }

        String username = authentication.getName();
        return studentRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Student not found with username: " + username));
    }
}