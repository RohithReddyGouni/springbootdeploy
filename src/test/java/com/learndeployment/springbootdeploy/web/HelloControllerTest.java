// Tests for the web layer; runs inside a Spring test application context.
package com.learndeployment.springbootdeploy.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// Enables MockMvc to call controllers without starting a real browser or port.
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// Loads the full Spring Boot application for this test class.
import org.springframework.boot.test.context.SpringBootTest;
// Activates src/test/resources/application-test.properties and @Profile("test") beans.
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Slice-style integration test: verifies the REST contract of /api/hello.
 */
@SpringBootTest // Brings up SpringbootdeployApplication and all beans (or mocks where configured).
@ActiveProfiles("test") // Uses the "test" profile so dev/prod logging does not apply.
@AutoConfigureMockMvc // Injects MockMvc to perform HTTP requests in-process.
class HelloControllerTest {

	// Test client that dispatches to DispatcherServlet (same stack as production, no network).
	@Autowired
	private MockMvc mockMvc;

	@Test
	void helloReturnsJson() throws Exception {
		// Perform GET /api/hello and assert HTTP 200 and JSON body shape.
		mockMvc.perform(get("/api/hello"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.message").value("Hello from Spring Boot"))
			.andExpect(jsonPath("$.requestId").exists());
	}
}
