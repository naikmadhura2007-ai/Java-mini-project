package com.example.Spring.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller providing basic application status endpoints.
 */
@RestController
public class HomeController {

	/**
	 * Health check endpoint returning basic SkillBridge application metadata.
	 *
	 * @return health status payload serialized as JSON
	 */
	@GetMapping("/api/health")
	public HealthResponse health() {
		return new HealthResponse(
				"SkillBridge",
				"Running",
				"Welcome to SkillBridge 2.0"
		);
	}

	/**
	 * Immutable JSON payload for the {@code /api/health} endpoint.
	 */
	public record HealthResponse(String application, String status, String message) {
	}
}
