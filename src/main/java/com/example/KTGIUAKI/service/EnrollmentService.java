package com.example.KTGIUAKI.service;

import com.example.KTGIUAKI.model.Course;
import com.example.KTGIUAKI.model.Enrollment;
import com.example.KTGIUAKI.model.Student;
import com.example.KTGIUAKI.repository.CourseRepository;
import com.example.KTGIUAKI.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
	private final EnrollmentRepository enrollmentRepository;
	private final CourseRepository courseRepository;

	@Transactional
	public void enroll(Student student, long courseId) {
		Course course = courseRepository.findById(courseId)
				.orElseThrow(() -> new IllegalArgumentException("Course not found"));

		if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
			return;
		}

		Enrollment enrollment = new Enrollment();
		enrollment.setStudent(student);
		enrollment.setCourse(course);
		enrollmentRepository.save(enrollment);
	}

	public List<Enrollment> listMyEnrollments(Student student) {
		return enrollmentRepository.findByStudentOrderByEnrollDateDesc(student);
	}
}
