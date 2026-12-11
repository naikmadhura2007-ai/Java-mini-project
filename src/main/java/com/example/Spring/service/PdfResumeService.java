package com.example.Spring.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Validates uploaded PDF resumes and extracts plain text using Apache PDFBox.
 */
@Service
public class PdfResumeService {

	private static final String PDF_MAGIC_HEADER = "%PDF-";

	/**
	 * Validates that the uploaded file is a non-empty PDF and extracts its text content.
	 *
	 * @param file uploaded multipart file from the registration form
	 * @return extracted text content from all pages of the PDF
	 * @throws IllegalArgumentException if the file is missing or not a valid PDF
	 * @throws IOException              if PDFBox cannot read the PDF file
	 */
	public String extractText(MultipartFile file) throws IOException {
		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Please select a PDF resume file to upload.");
		}

		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
			throw new IllegalArgumentException("Only PDF files (.pdf) are allowed.");
		}

		byte[] bytes = file.getBytes();
		if (!hasPdfHeader(bytes)) {
			throw new IllegalArgumentException("The uploaded file is not a valid PDF document.");
		}

		return extractTextFromBytes(bytes);
	}

	/**
	 * Extracts text directly from raw PDF bytes.
	 *
	 * @param pdfBytes raw PDF file bytes
	 * @return trimmed text extracted from the PDF
	 * @throws IOException if the PDF cannot be parsed
	 */
	public String extractTextFromBytes(byte[] pdfBytes) throws IOException {
		try (PDDocument document = Loader.loadPDF(pdfBytes)) {
			PDFTextStripper stripper = new PDFTextStripper();
			String text = stripper.getText(document);
			return text == null ? "" : text.trim();
		}
	}

	private boolean hasPdfHeader(byte[] bytes) {
		if (bytes == null || bytes.length < PDF_MAGIC_HEADER.length()) {
			return false;
		}
		String header = new String(bytes, 0, PDF_MAGIC_HEADER.length(), StandardCharsets.US_ASCII);
		return PDF_MAGIC_HEADER.equals(header);
	}
}
