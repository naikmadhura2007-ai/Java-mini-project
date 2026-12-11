package com.example.Spring.controller;

import com.example.Spring.model.Student;
import com.example.Spring.repository.StudentRepository;
import com.example.Spring.service.PdfResumeService;
import com.example.Spring.service.SkillExtractorService;
import java.io.IOException;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Web controller handling student registration, PDF resume upload, and the student dashboard.
 */
@Controller
public class StudentController {

	private static final int MAX_PREVIEW_LENGTH = 4000;

	private final StudentRepository studentRepository;
	private final PdfResumeService pdfResumeService;
	private final SkillExtractorService skillExtractorService;

	public StudentController(
			StudentRepository studentRepository,
			PdfResumeService pdfResumeService,
			SkillExtractorService skillExtractorService) {
		this.studentRepository = studentRepository;
		this.pdfResumeService = pdfResumeService;
		this.skillExtractorService = skillExtractorService;
	}

	/**
	 * Displays the student registration and PDF resume upload page.
	 */
	@GetMapping("/")
	public String showRegistrationPage(Model model) {
		model.addAttribute("supportedSkills", skillExtractorService.getSupportedSkills());
		model.addAttribute("studentCount", studentRepository.count());
		return "index";
	}

	/**
	 * Registers a student, optionally extracts skills if a PDF resume was attached, and saves to MySQL.
	 */
	@PostMapping("/register")
	public String registerStudent(
			@RequestParam String fullName,
			@RequestParam String email,
			@RequestParam(required = false, defaultValue = "") String phone,
			@RequestParam(required = false, defaultValue = "") String college,
			@RequestParam(value = "resume", required = false) MultipartFile resumeFile,
			RedirectAttributes redirectAttributes) {

		String cleanName = fullName == null ? "" : fullName.trim();
		String cleanEmail = email == null ? "" : email.trim();
		String cleanPhone = phone == null ? "" : phone.trim();
		String cleanCollege = college == null ? "" : college.trim();

		if (cleanName.isEmpty() || cleanEmail.isEmpty()) {
			preserveFormInputs(redirectAttributes, cleanName, cleanEmail, cleanPhone, cleanCollege);
			redirectAttributes.addFlashAttribute("errorMessage", "Full name and email address are required.");
			return "redirect:/";
		}

		if (studentRepository.findByEmailIgnoreCase(cleanEmail).isPresent()) {
			preserveFormInputs(redirectAttributes, cleanName, cleanEmail, cleanPhone, cleanCollege);
			redirectAttributes.addFlashAttribute("errorMessage",
					"A student with this email is already registered. Please use another email or view the dashboard.");
			return "redirect:/";
		}

		Student student = new Student();
		student.setFullName(cleanName);
		student.setEmail(cleanEmail);
		student.setPhone(cleanPhone);
		student.setCollege(cleanCollege);

		boolean hasResume = resumeFile != null && !resumeFile.isEmpty();
		if (hasResume) {
			try {
				applyResumeAnalysis(student, resumeFile);
			} catch (IllegalArgumentException ex) {
				preserveFormInputs(redirectAttributes, cleanName, cleanEmail, cleanPhone, cleanCollege);
				redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
				return "redirect:/";
			} catch (IOException ex) {
				preserveFormInputs(redirectAttributes, cleanName, cleanEmail, cleanPhone, cleanCollege);
				redirectAttributes.addFlashAttribute("errorMessage",
						"Could not read the uploaded PDF file. Please make sure it is a valid, unencrypted PDF.");
				return "redirect:/";
			}
		}

		Student savedStudent = studentRepository.save(student);
		if (!hasResume) {
			redirectAttributes.addFlashAttribute("successMessage",
					"Student profile saved! Please upload a PDF resume below to extract skills.");
			return "redirect:/upload/" + savedStudent.getId();
		}

		int skillCount = savedStudent.getSkillList().size();
		redirectAttributes.addFlashAttribute("successMessage",
				"Registration complete! Extracted " + skillCount + " technical skill(s) from your resume.");
		return "redirect:/dashboard/" + savedStudent.getId();
	}

	/**
	 * Displays the dedicated PDF resume upload page.
	 */
	@GetMapping("/upload")
	public String showUploadPage(Model model) {
		List<Student> students = studentRepository.findAllByOrderByCreatedAtDesc();
		model.addAttribute("students", students);
		model.addAttribute("selectedStudentId", students.isEmpty() ? null : students.get(0).getId());
		model.addAttribute("supportedSkills", skillExtractorService.getSupportedSkills());
		return "upload";
	}

	/**
	 * Displays the dedicated PDF resume upload page pre-selected for a specific student.
	 */
	@GetMapping("/upload/{id}")
	public String showUploadPageForStudent(
			@PathVariable Long id,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (!studentRepository.existsById(id)) {
			redirectAttributes.addFlashAttribute("errorMessage", "Student record not found.");
			return "redirect:/upload";
		}
		model.addAttribute("students", studentRepository.findAllByOrderByCreatedAtDesc());
		model.addAttribute("selectedStudentId", id);
		model.addAttribute("supportedSkills", skillExtractorService.getSupportedSkills());
		return "upload";
	}

	/**
	 * Handles PDF resume upload for an existing student, extracts skills, and updates MySQL.
	 */
	@PostMapping("/upload")
	public String uploadResumeForStudent(
			@RequestParam Long studentId,
			@RequestParam("resume") MultipartFile resumeFile,
			RedirectAttributes redirectAttributes) {
		Student student = studentRepository.findById(studentId).orElse(null);
		if (student == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Please select a valid registered student.");
			return "redirect:/upload";
		}

		try {
			applyResumeAnalysis(student, resumeFile);
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
			return "redirect:/upload/" + studentId;
		} catch (IOException ex) {
			redirectAttributes.addFlashAttribute("errorMessage",
					"Could not read the uploaded PDF file. Please make sure it is a valid, unencrypted PDF.");
			return "redirect:/upload/" + studentId;
		}

		studentRepository.save(student);
		int skillCount = student.getSkillList().size();
		redirectAttributes.addFlashAttribute("successMessage",
				"Resume uploaded! Extracted " + skillCount + " technical skill(s) for " + student.getFullName() + ".");
		return "redirect:/dashboard/" + studentId;
	}

	private void applyResumeAnalysis(Student student, MultipartFile resumeFile) throws IOException {
		String resumeText = pdfResumeService.extractText(resumeFile);
		List<String> matchedSkills = skillExtractorService.extractSkills(resumeText);
		student.setResumeFileName(resumeFile.getOriginalFilename());
		student.setExtractedSkills(String.join(", ", matchedSkills));
		student.setResumeTextPreview(truncatePreview(resumeText));
	}

	/**
	 * Displays the student dashboard with the latest registered student selected.
	 */
	@GetMapping("/dashboard")
	public String showDashboard(Model model) {
		List<Student> students = studentRepository.findAllByOrderByCreatedAtDesc();
		model.addAttribute("students", students);
		model.addAttribute("selectedStudent", students.isEmpty() ? null : students.get(0));
		return "dashboard";
	}

	/**
	 * Displays the dashboard focused on a specific student ID.
	 */
	@GetMapping("/dashboard/{id}")
	public String showStudentDashboard(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		Student selectedStudent = studentRepository.findById(id).orElse(null);
		if (selectedStudent == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Student record not found.");
			return "redirect:/dashboard";
		}
		model.addAttribute("students", studentRepository.findAllByOrderByCreatedAtDesc());
		model.addAttribute("selectedStudent", selectedStudent);
		return "dashboard";
	}

	/**
	 * Deletes a student record from MySQL.
	 */
	@PostMapping("/students/{id}/delete")
	public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		if (studentRepository.existsById(id)) {
			studentRepository.deleteById(id);
			redirectAttributes.addFlashAttribute("successMessage", "Student record deleted.");
		}
		return "redirect:/dashboard";
	}

	private void preserveFormInputs(
			RedirectAttributes redirectAttributes,
			String fullName,
			String email,
			String phone,
			String college) {
		redirectAttributes.addFlashAttribute("fullName", fullName);
		redirectAttributes.addFlashAttribute("email", email);
		redirectAttributes.addFlashAttribute("phone", phone);
		redirectAttributes.addFlashAttribute("college", college);
	}

	private String truncatePreview(String text) {
		if (text == null || text.length() <= MAX_PREVIEW_LENGTH) {
			return text;
		}
		return text.substring(0, MAX_PREVIEW_LENGTH) + "\n\n... (preview truncated)";
	}
}
