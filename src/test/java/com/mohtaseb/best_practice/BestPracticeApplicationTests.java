package com.mohtaseb.best_practice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Starts the whole app with a throwaway Postgres (TestcontainersConfiguration), so the tests check the real setup.
// MockMvc sends test HTTP requests to it without starting a real server.
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class BestPracticeApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	// Passes if the app starts, so a broken setting or missing bean fails here first.
	@Test
	void contextLoads() {
	}

	// Checks that each health endpoint answers "UP", since Docker and load balancers use them to decide if the app is alive and ready.
	// Runs once for each path below. "/actuator/health" also checks the database connection.
	@ParameterizedTest

	@ValueSource(strings = {"/actuator/health", "/actuator/health/liveness", "/actuator/health/readiness"})
	void healthEndpointsAreUp(String path) throws Exception {
		mockMvc.perform(get(path))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

}
