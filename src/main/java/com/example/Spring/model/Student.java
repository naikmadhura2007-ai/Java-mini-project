package com.example.Spring.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * JPA entity representing a registered student and their extracted resume skills.
 */
@Entity
@Table(name = "students")
public class Student {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String fullName;

	@Column(nullable = false, unique = true, length = 150)
	private String email;

	@Column(length = 30)
	private String phone;

	@Column(length = 200)
	private String college;

	@Column(length = 255)
	private String resumeFileName;

	@Column(length = 1000)
	private String extractedSkills;

	@Column(columnDefinition = "TEXT")
	private String resumeTextPreview;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}

	/**
	 * Splits the comma-separated skill string into a list for display on the dashboard.
	 *
	 * @return list of extracted skills, or an empty list if none were found
	 */
	public List<String> getSkillList() {
		if (extractedSkills == null || extractedSkills.isBlank()) {
			return Collections.emptyList();
		}
		return Arrays.stream(extractedSkills.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getCollege() {
		return college;
	}

	public void setCollege(String college) {
		this.college = college;
	}

	public String getResumeFileName() {
		return resumeFileName;
	}

	public void setResumeFileName(String resumeFileName) {
		this.resumeFileName = resumeFileName;
	}

	public String getExtractedSkills() {
		return extractedSkills;
	}

	public void setExtractedSkills(String extractedSkills) {
		this.extractedSkills = extractedSkills;
	}

	public String getResumeTextPreview() {
		return resumeTextPreview;
	}

	public void setResumeTextPreview(String resumeTextPreview) {
		this.resumeTextPreview = resumeTextPreview;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public String getFormattedCreatedAt() {
		if (createdAt == null) {
			return "";
		}
		return createdAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
}
