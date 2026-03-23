package com.example.KTGIUAKI.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.service.EnrollmentService;
import com.example.KTGIUAKI.service.StudentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MyCoursesController {
	private final EnrollmentService enrollmentService;
	private final StudentService studentService;

	@GetMapping("/my-courses")
	public String myCourses(Authentication authentication, Model model) {
		Student student = studentService.requireByUsername(authentication.getName());
		model.addAttribute("enrollments", enrollmentService.listMyEnrollments(student));
		return "my-courses";
	}
}
