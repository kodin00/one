package dev.kodin.one.core;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class ArchitectureBoundaryTest {
	@Test
	void galleryCoreDoesNotImportChromeAndGristle() throws IOException {
		Path core = Path.of("src/main/java/dev/kodin/one/core");

		try (var files = Files.walk(core)) {
			for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
				String source = Files.readString(file);
				assertFalse(
						source.contains("gallery.chromegristle"),
						() -> "Core must not depend on a gallery module: " + file
				);
			}
		}
	}
}
