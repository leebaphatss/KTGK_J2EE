package com.example.KTGIUAKI.service;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.KTGIUAKI.model.Course;
import com.example.KTGIUAKI.repository.CourseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CourseService {
	private final CourseRepository courseRepository;

	public Page<Course> listCourses(String query, Pageable pageable) {
		if (query == null || query.isBlank()) {
			return courseRepository.findAll(pageable);
		}
		return courseRepository.findByNameContainingIgnoreCase(query.trim(), pageable);
	}

	public Optional<Course> findById(long id) {
		return courseRepository.findWithCategoryById(id);
	}

	public Course save(Course course) {
		return courseRepository.save(course);
	}

	public void deleteById(long id) {
		courseRepository.deleteById(id);
	}
}
