package com.example.KTGIUAKI.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.KTGIUAKI.model.Role;
import com.example.KTGIUAKI.model.RoleName;
import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.repository.RoleRepository;
import com.example.KTGIUAKI.repository.StudentRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

	@Bean
	CommandLineRunner seedRolesAndAdmin(RoleRepository roleRepository,
							StudentRepository studentRepository,
							PasswordEncoder passwordEncoder) {
		return args -> {
			Role adminRole = roleRepository.findByName(RoleName.ADMIN)
					.orElseGet(() -> roleRepository.save(new Role(RoleName.ADMIN)));
			roleRepository.findByName(RoleName.STUDENT)
					.orElseGet(() -> roleRepository.save(new Role(RoleName.STUDENT)));

			Student admin = studentRepository.findByUsername("admin").orElse(null);
			if (admin == null) {
				admin = new Student();
				admin.setUsername("admin");
				admin.setEmail("admin@example.com");
				admin.setPassword(passwordEncoder.encode("admin123"));
				admin.getRoles().add(adminRole);
				studentRepository.save(admin);
				return;
			}

			boolean changed = false;
			boolean hasAdminRole = admin.getRoles().stream()
					.anyMatch(r -> r != null && r.getName() == RoleName.ADMIN);
			if (!hasAdminRole) {
				admin.getRoles().add(adminRole);
				changed = true;
			}

			String existingPassword = admin.getPassword();
			// If legacy DB has plain-text passwords, encode once so login works.
			if (existingPassword == null || !existingPassword.startsWith("$2")) {
				admin.setPassword(passwordEncoder.encode("admin123"));
				changed = true;
			}

			if (changed) {
				studentRepository.save(admin);
			}
		};
	}
}
