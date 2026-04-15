// Root package for this Spring Boot application.
package com.learndeployment.springbootdeploy;

// Bootstraps the Spring application context from the classpath.
import org.springframework.boot.SpringApplication;
// Marks the main class and enables component scanning in this package (and below).
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Spring Boot app. Running this class starts an embedded web server
 * (Tomcat by default) and loads beans (controllers, configuration, etc.).
 */
@SpringBootApplication
public class SpringbootdeployApplication {

	/**
	 * JVM entry: delegates to Spring Boot to start the application context.
	 *
	 * @param args command-line arguments (e.g. --spring.profiles.active=prod)
	 */
	public static void main(String[] args) {
		// Launches Spring; returns only when the context shuts down.
		SpringApplication.run(SpringbootdeployApplication.class, args);
	}

}
