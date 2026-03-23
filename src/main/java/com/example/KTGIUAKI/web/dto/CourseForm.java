package com.example.KTGIUAKI.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CourseForm {
	@NotBlank
	@Size(max = 200)
	private String name;

	@NotNull
	@Min(1)
	private Integer credits;

	@NotBlank
	@Size(max = 120)
	private String lecturer;

	private Long categoryId;

	@Size(max = 500)
	private String imageUrl;
}
