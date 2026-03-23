package com.example.KTGIUAKI.service;

import com.example.KTGIUAKI.model.Role;
import com.example.KTGIUAKI.model.RoleName;
import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.repository.RoleRepository;
import com.example.KTGIUAKI.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {
	private final StudentRepository studentRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public Student registerStudent(String username, String rawPassword, String email) {
		if (studentRepository.existsByUsername(username)) {
			throw new IllegalArgumentException("Username already exists");
		}
		if (studentRepository.existsByEmail(email)) {
			throw new IllegalArgumentException("Email already exists");
		}

		Role studentRole = roleRepository.findByName(RoleName.STUDENT)
				.orElseThrow(() -> new IllegalStateException("Role STUDENT not found"));

		Student student = new Student();
		student.setUsername(username);
		student.setEmail(email);
		student.setPassword(passwordEncoder.encode(rawPassword));
		student.getRoles().add(studentRole);
		return studentRepository.save(student);
	}

	public Student requireByUsername(String username) {
		return studentRepository.findByUsername(username)
				.orElseThrow(() -> new IllegalArgumentException("User not found"));
	}
}
