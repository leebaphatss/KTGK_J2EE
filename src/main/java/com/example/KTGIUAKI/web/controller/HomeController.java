package com.example.KTGIUAKI.web.controller;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.KTGIUAKI.model.Enrollment;
import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.service.CourseService;
import com.example.KTGIUAKI.service.EnrollmentService;
import com.example.KTGIUAKI.service.StudentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {
	private final CourseService courseService;
	private final StudentService studentService;
	private final EnrollmentService enrollmentService;

	@GetMapping({"/", "/home", "/courses"})
	public String home(
			@RequestParam(value = "q", required = false) String q,
			@RequestParam(value = "page", defaultValue = "0") int page,
			Model model,
			Authentication authentication
	) {
		PageRequest pageable = PageRequest.of(Math.max(page, 0), 5, Sort.by("id").descending());
		Page<com.example.KTGIUAKI.model.Course> courses = courseService.listCourses(q, pageable);

		model.addAttribute("courses", courses);
		model.addAttribute("q", q == null ? "" : q);

		Set<Long> enrolledCourseIds = Set.of();
		if (authentication != null && authentication.isAuthenticated() && hasRole(authentication, "ROLE_STUDENT")) {
			Student student = studentService.requireByUsername(authentication.getName());
			enrolledCourseIds = enrollmentService.listMyEnrollments(student).stream()
					.map(Enrollment::getCourse)
					.map(c -> c.getId())
					.collect(Collectors.toSet());
		}
		model.addAttribute("enrolledCourseIds", enrolledCourseIds);

		return "home";
	}

	private boolean hasRole(Authentication authentication, String role) {
		return authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role));
	}
}
