package com.mohtaseb.best_practice;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Gives tests their own throwaway Postgres in Docker, so they need no .env file and no running database.
// Tests use it with @Import(TestcontainersConfiguration.class).
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

	// Uses the same Postgres version as compose.yaml, so tests match local development. PostgresVersionSyncTest checks this.
	static final String POSTGRES_IMAGE = "postgres:18";

	// Starts the Postgres container for the tests.
	// @ServiceConnection hands its URL, user and password to Spring Boot, in place of spring.datasource.* in application.properties.
	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer(POSTGRES_IMAGE);
	}

}
