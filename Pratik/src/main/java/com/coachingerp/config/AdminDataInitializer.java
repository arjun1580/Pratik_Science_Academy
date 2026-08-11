package com.coachingerp.config;

import com.coachingerp.entity.Role;
import com.coachingerp.entity.Teacher;
import com.coachingerp.entity.users;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Profile("!test")
@DependsOn("entityManagerFactory")
@RequiredArgsConstructor
public class AdminDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-username}")
    private String adminUsername;

    @Value("${app.bootstrap.admin-password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        users admin = userRepository.findByUsernameIgnoreCase(adminUsername).orElseGet(() -> {
            users bootstrapAdmin = new users();
            bootstrapAdmin.setUsername(adminUsername);
            bootstrapAdmin.setPassword(passwordEncoder.encode(adminPassword));
            bootstrapAdmin.setRole(Role.ADMIN);
            bootstrapAdmin.setActive(true);
            return userRepository.save(bootstrapAdmin);
        });

        teacherRepository.findByUserId(admin.getId()).orElseGet(() -> {
            Teacher teacher = new Teacher();
            teacher.setUser(admin);
            teacher.setEmployeeCode("BOOTSTRAP-ADMIN");
            teacher.setFirstName("Admin");
            teacher.setLastName("User");
            teacher.setPhone("0000000000");
            teacher.setJoiningDate(LocalDate.now());
            return teacherRepository.save(teacher);
        });
    }
}
