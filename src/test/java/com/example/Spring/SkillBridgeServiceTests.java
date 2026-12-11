package com.example.Spring;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.Spring.service.PdfResumeService;
import com.example.Spring.service.SkillExtractorService;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class SkillBridgeServiceTests {

	private final PdfResumeService pdfResumeService = new PdfResumeService();
	private final SkillExtractorService skillExtractorService = new SkillExtractorService();

	@Test
	void extractsTextAndSkillsFromValidPdfResume() throws Exception {
		byte[] pdfBytes;
		try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			PDPage page = new PDPage();
			doc.addPage(page);
			try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
				cs.beginText();
				cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
				cs.newLineAtOffset(50, 700);
				cs.showText("Skills: Java, Python, C, C++, SQL, HTML, CSS, JavaScript, React");
				cs.endText();
			}
			doc.save(out);
			pdfBytes = out.toByteArray();
		}

		MockMultipartFile pdfFile = new MockMultipartFile(
				"resume",
				"student-resume.pdf",
				"application/pdf",
				pdfBytes);

		String extractedText = pdfResumeService.extractText(pdfFile);
		assertTrue(extractedText.contains("Java"));

		List<String> skills = skillExtractorService.extractSkills(extractedText);
		assertEquals(
				List.of("Java", "Python", "C", "C++", "SQL", "HTML", "CSS", "JavaScript", "React"),
				skills);
	}

	@Test
	void avoidsFalsePositiveSkillMatches() {
		List<String> skills = skillExtractorService.extractSkills("Built UI with JavaScript, React, and C++.");
		assertTrue(skills.contains("JavaScript"));
		assertTrue(skills.contains("React"));
		assertTrue(skills.contains("C++"));
		assertFalse(skills.contains("Java"));
		assertFalse(skills.contains("C"));
	}

	@Test
	void rejectsNonPdfUpload() {
		MockMultipartFile textFile = new MockMultipartFile(
				"resume",
				"resume.txt",
				"text/plain",
				"Java Python SQL".getBytes(StandardCharsets.UTF_8));

		assertThrows(IllegalArgumentException.class, () -> pdfResumeService.extractText(textFile));
	}
}
