package com.example.courseapp.service;

import com.example.courseapp.entity.Role;
import com.example.courseapp.entity.Student;
import com.example.courseapp.repository.RoleRepository;
import com.example.courseapp.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
        OAuth2User oAuth2User = delegate.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException("Email not found from Google account");
        }

        Optional<Student> existingStudent = studentRepository.findByEmail(email);

        if (existingStudent.isEmpty()) {
            Student student = new Student();

            String username = generateUsername(email, name);
            student.setUsername(username);
            student.setEmail(email);

            // OAuth2 login không dùng password thật, nhưng cột password vẫn bắt buộc
            student.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));

            Role studentRole = roleRepository.findByName("STUDENT")
                    .orElseThrow(() -> new RuntimeException("Role STUDENT not found"));

            student.getRoles().add(studentRole);
            studentRepository.save(student);
        }

        return oAuth2User;
    }

    private String generateUsername(String email, String name) {
        String baseUsername;

        if (name != null && !name.isBlank()) {
            baseUsername = name.trim().toLowerCase().replaceAll("\\s+", "");
        } else {
            baseUsername = email.split("@")[0].toLowerCase();
        }

        String username = baseUsername;
        int count = 1;

        while (studentRepository.findByUsername(username).isPresent()) {
            username = baseUsername + count;
            count++;
        }

        return username;
    }
}