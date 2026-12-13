package com.campusmind.service;

import com.campusmind.entity.Student;
import com.campusmind.repository.StudentRepository;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Locale;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService implements UserDetailsService {

    private final StudentRepository students;
    private final PasswordEncoder encoder;

    public StudentService(StudentRepository students, PasswordEncoder encoder) {
        this.students = students;
        this.encoder = encoder;
    }

    public void register(String name, String email, String password) {
        String cleanEmail = normalise(email);
        if (students.findByEmail(cleanEmail).isPresent()) {
            throw new IllegalArgumentException("That email is already registered. Log in instead.");
        }
        // BCrypt only reads the first 72 bytes.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("That password is too long.");
        }
        students.save(new Student(name.strip(), cleanEmail, encoder.encode(password)));
    }

    /** The logged-in student. All data lookups start from this object. */
    public Student current(Principal principal) {
        return students.findByEmail(principal.getName()).orElseThrow();
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Student student = students.findByEmail(normalise(email))
                .orElseThrow(() -> new UsernameNotFoundException("No such student"));
        return User.withUsername(student.getEmail()).password(student.getPassword()).roles("STUDENT").build();
    }

    private String normalise(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
