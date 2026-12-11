package com.example.Spring;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.Spring.controller.HomeController;
import com.example.Spring.controller.StudentController;
import com.example.Spring.model.Student;
import com.example.Spring.repository.StudentRepository;
import com.example.Spring.service.PdfResumeService;
import com.example.Spring.service.SkillExtractorService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {StudentController.class, HomeController.class})
class StudentControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private StudentRepository studentRepository;

	@MockitoBean
	private PdfResumeService pdfResumeService;

	@MockitoBean
	private SkillExtractorService skillExtractorService;

	@Test
	void registrationPageLoads() throws Exception {
		when(skillExtractorService.getSupportedSkills()).thenReturn(List.of("Java", "Python", "SQL"));
		when(studentRepository.count()).thenReturn(0L);

		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(view().name("index"));
	}

	@Test
	void uploadPageLoads() throws Exception {
		when(studentRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());
		when(skillExtractorService.getSupportedSkills()).thenReturn(List.of("Java", "SQL"));

		mockMvc.perform(get("/upload"))
				.andExpect(status().isOk())
				.andExpect(view().name("upload"));
	}

	@Test
	void dashboardPageLoadsWithStudentSkills() throws Exception {
		Student student = new Student();
		student.setId(1L);
		student.setFullName("Aarav Sharma");
		student.setEmail("aarav@example.com");
		student.setResumeFileName("resume.pdf");
		student.setExtractedSkills("Java, SQL, React");

		when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
		when(studentRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(student));

		mockMvc.perform(get("/dashboard/1"))
				.andExpect(status().isOk())
				.andExpect(view().name("dashboard"))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Aarav Sharma")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("React")));
	}

	@Test
	void registeringWithoutResumeRedirectsToUploadPage() throws Exception {
		Student saved = new Student();
		saved.setId(5L);
		saved.setFullName("Meera Patel");
		saved.setEmail("meera@example.com");

		when(studentRepository.findByEmailIgnoreCase("meera@example.com")).thenReturn(Optional.empty());
		when(studentRepository.save(any(Student.class))).thenReturn(saved);

		mockMvc.perform(multipart("/register")
				.param("fullName", "Meera Patel")
				.param("email", "meera@example.com"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/upload/5"));
	}

	@Test
	void uploadingPdfUpdatesStudentAndRedirectsToDashboard() throws Exception {
		Student existing = new Student();
		existing.setId(5L);
		existing.setFullName("Meera Patel");
		existing.setEmail("meera@example.com");

		MockMultipartFile pdf = new MockMultipartFile(
				"resume", "meera-resume.pdf", "application/pdf", "%PDF-1.4 sample".getBytes());

		when(studentRepository.findById(5L)).thenReturn(Optional.of(existing));
		when(pdfResumeService.extractText(any())).thenReturn("Java SQL HTML");
		when(skillExtractorService.extractSkills("Java SQL HTML")).thenReturn(List.of("Java", "SQL", "HTML"));
		when(studentRepository.save(any(Student.class))).thenReturn(existing);

		mockMvc.perform(multipart("/upload")
				.file(pdf)
				.param("studentId", "5"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/dashboard/5"));
	}

	@Test
	void healthEndpointReturnsJson() throws Exception {
		mockMvc.perform(get("/api/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.application").value("SkillBridge"))
				.andExpect(jsonPath("$.status").value("Running"))
				.andExpect(jsonPath("$.message").value("Welcome to SkillBridge 2.0"));
	}
}
