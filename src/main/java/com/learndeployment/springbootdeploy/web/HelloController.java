// Web layer: REST controllers that handle HTTP requests.
package com.learndeployment.springbootdeploy.web;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
// Populated when spring-boot-maven-plugin build-info runs (META-INF/build-info.properties).
import org.springframework.boot.info.BuildProperties;
// Gives access to active Spring profiles and other environment properties.
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sample REST API used to verify deployment and profile-specific behavior.
 * Logs include requestId so you can correlate HTTP calls with CloudWatch log lines.
 */
@RestController // Serializes return values as JSON by default; combines @Controller + @ResponseBody.
@RequestMapping("/api") // Prefix for all handler methods in this class.
public class HelloController {

	// SLF4J logger; output goes to console (and in AWS, typically to CloudWatch via the driver).
	private static final Logger log = LoggerFactory.getLogger(HelloController.class);

	// Spring-provided view of environment (profiles, properties, etc.).
	private final Environment environment;

	// Optional: null if build-info was not generated (e.g. some IDE runs without package).
	private final BuildProperties buildProperties;

	public HelloController(Environment environment, @Autowired(required = false) BuildProperties buildProperties) {
		this.environment = environment;
		this.buildProperties = buildProperties;
	}

	/**
	 * GET /api/hello — returns a small JSON payload and logs a line you can search in logs.
	 */
	@GetMapping("/hello") // HTTP GET on /api/hello (combined with class-level @RequestMapping).
	public Map<String, Object> hello() {
		// Correlation id for this request; appears in both HTTP response and log line.
		String requestId = UUID.randomUUID().toString();
		// Active profiles come from SPRING_PROFILES_ACTIVE or --spring.profiles.active.
		String[] profiles = environment.getActiveProfiles();
		String profile = profiles.length > 0 ? String.join(",", profiles) : "default";

		// Structured key=value text helps CloudWatch Logs Insights queries (filter by requestId or profile).
		log.info("requestId={} profile={} path=/api/hello", requestId, profile);

		// LinkedHashMap preserves insertion order in JSON output for readability.
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("message", "Hello from Spring Boot");
		body.put("activeProfiles", Arrays.asList(profiles.length > 0 ? profiles : new String[] { "default" }));
		body.put("requestId", requestId);
		if (buildProperties != null) {
			body.put("version", buildProperties.getVersion());
			body.put("buildTime", buildProperties.getTime() != null ? buildProperties.getTime().toString() : null);
		}
		return body;
	}
}
