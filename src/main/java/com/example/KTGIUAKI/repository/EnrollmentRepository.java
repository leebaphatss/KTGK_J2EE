package com.example.KTGIUAKI.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.KTGIUAKI.model.Course;
import com.example.KTGIUAKI.model.Enrollment;
import com.example.KTGIUAKI.model.Student;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
	boolean existsByStudentAndCourse(Student student, Course course);

	@EntityGraph(attributePaths = {"course"})
	List<Enrollment> findByStudentOrderByEnrollDateDesc(Student student);
}
