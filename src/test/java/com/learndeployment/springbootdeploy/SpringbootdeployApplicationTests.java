// Smoke test: ensures the Spring context starts with the test profile.
package com.learndeployment.springbootdeploy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies that the application context loads (beans wire correctly, no missing config).
 */
@SpringBootTest // Boots the same application as production, with test stubs where needed.
@ActiveProfiles("test") // Aligns with src/test/resources/application-test.properties.
class SpringbootdeployApplicationTests {

	@Test
	void contextLoads() {
		// If the context failed to start, this test would error before reaching here.
	}

}
