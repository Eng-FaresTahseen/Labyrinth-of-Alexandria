package com.alexu.cse223.labyrinth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class LabyrinthApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void mainStartsTheApplication() {
		// no web server: nothing listens on a port while the test runs
		assertDoesNotThrow(() -> LabyrinthApplication.main(
				new String[] {"--spring.main.web-application-type=none"}));
	}

	@Test
	void applicationClassCanBeInstantiated() {
		assertNotNull(new LabyrinthApplication());
	}

}
