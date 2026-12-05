package com.grantcompliance.portal.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** NFR-004: no default credential in AuthProperties or in the main sources. Case TC-API-043. Layer api. */
class AuthPropertiesNoDefaultTest {

    @Test
    @DisplayName("TC-API-043 AuthProperties has no default credential and sources hold no credential literal")
    void tcApi043NoDefaultCredential() throws IOException {
        AuthProperties properties = new AuthProperties();
        assertThat(properties.getUsername()).isNull();
        assertThat(properties.getPassword()).isNull();

        Path main = Paths.get("src/main");
        assertThat(main).as("run from the module root (modules/api)").isDirectory();

        List<String> yamlLines = Files.readAllLines(main.resolve("resources/application.yml"));
        assertThat(yamlLines.stream().map(String::strip).filter(line -> line.startsWith("username:")).toList())
                .containsExactly("username: ${GRANT_AUTH_USERNAME}");
        assertThat(yamlLines.stream().map(String::strip).filter(line -> line.startsWith("password:")).toList())
                .containsExactly("password: ${GRANT_AUTH_PASSWORD}");

        try (Stream<Path> files = Files.walk(main)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                String text = Files.readString(file);
                assertThat(text).as(file.toString()).doesNotContain("setUsername(\"").doesNotContain("setPassword(\"");
                assertThat(text).as(file.toString())
                        .doesNotContainPattern("grantcompliance\\.auth\\.(username|password)\\s*[=:]\\s*[^$\\s]");
            }
        }
    }
}
