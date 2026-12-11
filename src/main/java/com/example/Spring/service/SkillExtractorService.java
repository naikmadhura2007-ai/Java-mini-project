package com.example.Spring.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * Extracts common technical skills from plain resume text using boundary-safe patterns.
 */
@Service
public class SkillExtractorService {

	private static final Map<String, Pattern> SKILL_PATTERNS = buildSkillPatterns();

	private static Map<String, Pattern> buildSkillPatterns() {
		Map<String, Pattern> patterns = new LinkedHashMap<>();
		patterns.put("Java", Pattern.compile("(?i)(?<![a-zA-Z0-9])java(?![a-zA-Z0-9])"));
		patterns.put("Python", Pattern.compile("(?i)(?<![a-zA-Z0-9])python(?![a-zA-Z0-9])"));
		patterns.put("C", Pattern.compile("(?i)(?<![a-zA-Z0-9+#])c(?![a-zA-Z0-9+#])"));
		patterns.put("C++", Pattern.compile("(?i)(?<![a-zA-Z0-9])c\\+\\+(?![a-zA-Z])"));
		patterns.put("SQL", Pattern.compile("(?i)(?<![a-zA-Z0-9])sql(?![a-zA-Z0-9])"));
		patterns.put("MySQL", Pattern.compile("(?i)(?<![a-zA-Z0-9])mysql(?![a-zA-Z0-9])"));
		patterns.put("HTML", Pattern.compile("(?i)(?<![a-zA-Z0-9])html5?(?![a-zA-Z0-9])"));
		patterns.put("CSS", Pattern.compile("(?i)(?<![a-zA-Z0-9])css3?(?![a-zA-Z0-9])"));
		patterns.put("JavaScript", Pattern.compile("(?i)(?<![a-zA-Z0-9])javascript(?![a-zA-Z0-9])"));
		patterns.put("React", Pattern.compile("(?i)(?<![a-zA-Z0-9])react(?:\\.?js)?(?![a-zA-Z0-9])"));
		patterns.put("Spring Boot", Pattern.compile("(?i)(?<![a-zA-Z0-9])spring\\s+boot(?![a-zA-Z0-9])"));
		patterns.put("Git", Pattern.compile("(?i)(?<![a-zA-Z0-9])git(?![a-zA-Z0-9])"));
		return patterns;
	}

	/**
	 * Scans extracted resume text and returns the ordered list of matched technical skills.
	 *
	 * @param resumeText plain text extracted from a PDF resume
	 * @return list of unique matched skill names
	 */
	public List<String> extractSkills(String resumeText) {
		List<String> matched = new ArrayList<>();
		if (resumeText == null || resumeText.isBlank()) {
			return matched;
		}
		for (Map.Entry<String, Pattern> entry : SKILL_PATTERNS.entrySet()) {
			if (entry.getValue().matcher(resumeText).find()) {
				matched.add(entry.getKey());
			}
		}
		return matched;
	}

	/**
	 * Returns all technical skill names supported by the extractor.
	 *
	 * @return ordered list of supported skills
	 */
	public List<String> getSupportedSkills() {
		return List.copyOf(SKILL_PATTERNS.keySet());
	}
}
