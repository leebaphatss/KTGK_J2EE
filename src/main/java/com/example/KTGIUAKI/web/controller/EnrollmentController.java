package com.example.KTGIUAKI.web.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.service.EnrollmentService;
import com.example.KTGIUAKI.service.StudentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class EnrollmentController {
	private final EnrollmentService enrollmentService;
	private final StudentService studentService;

	@PostMapping("/enroll/{courseId}")
	public String enroll(@PathVariable("courseId") long courseId,
					 Authentication authentication,
					 @RequestParam(value = "redirect", defaultValue = "/home") String redirect) {
		Student student = studentService.requireByUsername(authentication.getName());
		enrollmentService.enroll(student, courseId);
		return "redirect:" + redirect;
	}
}
