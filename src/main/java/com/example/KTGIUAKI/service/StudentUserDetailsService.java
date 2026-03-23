package com.example.KTGIUAKI.service;

import com.example.KTGIUAKI.model.Role;
import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentUserDetailsService implements UserDetailsService {
	private final StudentRepository studentRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Student student = studentRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		return new User(
				student.getUsername(),
				student.getPassword(),
				student.getRoles().stream()
						.map(Role::getName)
						.map(Enum::name)
						.map(role -> "ROLE_" + role)
						.map(SimpleGrantedAuthority::new)
						.collect(Collectors.toSet())
		);
	}
}
