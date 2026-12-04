package com.mohtaseb.best_practice;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

// Fails if compose.yaml and TestcontainersConfiguration use different Postgres versions (like when Dependabot updates only compose.yaml).
// Plain unit test with no Spring and no Docker, so it's fast.
class PostgresVersionSyncTest {

	@Test
	void composeAndTestsUseTheSamePostgresImage() throws IOException {
		// Finds the "image: postgres:..." line in compose.yaml.
		String compose = Files.readString(Path.of("compose.yaml"));
		Matcher image = Pattern.compile("image:\\s*(postgres:\\S+)").matcher(compose);

		// Fails with a clear message if that line is missing or the two versions differ.
		assertThat(image.find()).as("compose.yaml should have an 'image: postgres:...' line").isTrue();
		assertThat(image.group(1))
				.as("Postgres image in compose.yaml vs TestcontainersConfiguration.POSTGRES_IMAGE, update both together")
				.isEqualTo(TestcontainersConfiguration.POSTGRES_IMAGE);
	}

}
