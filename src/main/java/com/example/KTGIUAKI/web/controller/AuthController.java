package com.example.KTGIUAKI.web.controller;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.KTGIUAKI.service.StudentService;
import com.example.KTGIUAKI.web.dto.RegisterForm;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {
	private final StudentService studentService;
	private final Environment environment;

	@GetMapping("/login")
	public String login(Model model) {
		String googleClientId = environment.getProperty("spring.security.oauth2.client.registration.google.client-id");
		model.addAttribute("googleEnabled", googleClientId != null && !googleClientId.isBlank());
		return "auth/login";
	}

	@GetMapping("/register")
	public String registerForm(Model model) {
		model.addAttribute("form", new RegisterForm());
		return "auth/register";
	}

	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("form") RegisterForm form,
						 BindingResult bindingResult,
						 Model model) {
		if (!form.getPassword().equals(form.getConfirmPassword())) {
			bindingResult.rejectValue("confirmPassword", "confirmPassword", "Passwords do not match");
		}

		if (bindingResult.hasErrors()) {
			return "auth/register";
		}

		try {
			studentService.registerStudent(form.getUsername().trim(), form.getPassword(), form.getEmail().trim());
			return "redirect:/login?registered";
		} catch (IllegalArgumentException ex) {
			model.addAttribute("error", ex.getMessage());
			return "auth/register";
		}
	}
}
