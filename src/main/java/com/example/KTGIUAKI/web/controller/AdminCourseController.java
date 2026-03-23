package com.example.KTGIUAKI.web.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.KTGIUAKI.model.Category;
import com.example.KTGIUAKI.model.Course;
import com.example.KTGIUAKI.repository.CategoryRepository;
import com.example.KTGIUAKI.service.CourseService;
import com.example.KTGIUAKI.web.dto.CourseForm;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/courses")
public class AdminCourseController {
	private final CourseService courseService;
	private final CategoryRepository categoryRepository;

	private void addCategories(Model model) {
		model.addAttribute("categories", categoryRepository.findAll(Sort.by("name").ascending()));
	}

	@GetMapping
	public String list(@RequestParam(value = "page", defaultValue = "0") int page, Model model) {
		PageRequest pageable = PageRequest.of(Math.max(page, 0), 10, Sort.by("id").descending());
		Page<Course> courses = courseService.listCourses(null, pageable);
		model.addAttribute("courses", courses);
		return "admin/course-list";
	}

	@GetMapping("/new")
	public String createForm(Model model) {
		model.addAttribute("form", new CourseForm());
		model.addAttribute("mode", "create");
		addCategories(model);
		return "admin/course-form";
	}

	@PostMapping
	public String create(@Valid @ModelAttribute("form") CourseForm form, BindingResult bindingResult, Model model) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("mode", "create");
			addCategories(model);
			return "admin/course-form";
		}

		Course course = new Course();
		course.setName(form.getName().trim());
		course.setCredits(form.getCredits());
		course.setLecturer(form.getLecturer().trim());
		course.setImageUrl(form.getImageUrl() == null ? null : form.getImageUrl().trim());
		if (form.getCategoryId() != null) {
			Category category = categoryRepository.findById(form.getCategoryId()).orElse(null);
			course.setCategory(category);
		}
		try {
			courseService.save(course);
		} catch (DataIntegrityViolationException ex) {
			bindingResult.reject("saveError", "Cannot save. Check database constraints (required columns / foreign keys / unique fields). ");
			model.addAttribute("mode", "create");
			addCategories(model);
			return "admin/course-form";
		}
		return "redirect:/admin/courses";
	}

	@GetMapping("/{id}/edit")
	public String editForm(@PathVariable("id") long id, Model model) {
		Course course = courseService.findById(id).orElseThrow();
		CourseForm form = new CourseForm();
		form.setName(course.getName());
		form.setCredits(course.getCredits());
		form.setLecturer(course.getLecturer());
		form.setImageUrl(course.getImageUrl());
		form.setCategoryId(course.getCategory() == null ? null : course.getCategory().getId());

		model.addAttribute("form", form);
		model.addAttribute("mode", "edit");
		model.addAttribute("courseId", id);
		addCategories(model);
		return "admin/course-form";
	}

	@PostMapping("/{id}")
	public String edit(@PathVariable("id") long id,
					 @Valid @ModelAttribute("form") CourseForm form,
					 BindingResult bindingResult,
					 Model model) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("mode", "edit");
			model.addAttribute("courseId", id);
			addCategories(model);
			return "admin/course-form";
		}

		Course course = courseService.findById(id).orElseThrow();
		course.setName(form.getName().trim());
		course.setCredits(form.getCredits());
		course.setLecturer(form.getLecturer().trim());
		course.setImageUrl(form.getImageUrl() == null ? null : form.getImageUrl().trim());
		if (form.getCategoryId() == null) {
			course.setCategory(null);
		} else {
			Category category = categoryRepository.findById(form.getCategoryId()).orElse(null);
			course.setCategory(category);
		}
		try {
			courseService.save(course);
		} catch (DataIntegrityViolationException ex) {
			bindingResult.reject("saveError", "Cannot save. Check database constraints (required columns / foreign keys / unique fields). ");
			model.addAttribute("mode", "edit");
			model.addAttribute("courseId", id);
			addCategories(model);
			return "admin/course-form";
		}
		return "redirect:/admin/courses";
	}

	@PostMapping("/{id}/delete")
	public String delete(@PathVariable("id") long id) {
		courseService.deleteById(id);
		return "redirect:/admin/courses";
	}
}
