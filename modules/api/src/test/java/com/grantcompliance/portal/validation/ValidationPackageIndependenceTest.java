package com.grantcompliance.portal.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** NFR-001, BR-006, FR-012: the validation package must not depend on the ai package. Case TC-API-018. Layer api. */
class ValidationPackageIndependenceTest {

    private static final String AI_PACKAGE = "com.grantcompliance.portal.ai";
    private static final String VALIDATION_PACKAGE = "com.grantcompliance.portal.validation";

    @Test
    @DisplayName("TC-API-018 validation package has no dependency on the ai package")
    void tcApi018ValidationPackageIndependentOfAi() throws IOException, URISyntaxException, ClassNotFoundException {
        Path classesRoot = Paths.get(ValidationEngine.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path packageDir = classesRoot.resolve(VALIDATION_PACKAGE.replace('.', '/'));
        assertThat(packageDir).isDirectory();

        List<String> classNames = new ArrayList<>();
        try (Stream<Path> files = Files.list(packageDir)) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                if (name.endsWith(".class")) {
                    classNames.add(VALIDATION_PACKAGE + "." + name.substring(0, name.length() - ".class".length()));
                }
            }
        }
        // Guard against a vacuous pass: engine, 4 rules, rule interface, 3 records, enum = 10 types at least.
        assertThat(classNames).hasSizeGreaterThanOrEqualTo(10);

        List<String> offenders = new ArrayList<>();
        for (String className : classNames) {
            Class<?> type = Class.forName(className, false, ValidationEngine.class.getClassLoader());
            collect(offenders, className, String.valueOf(type.getGenericSuperclass()));
            for (java.lang.reflect.Type iface : type.getGenericInterfaces()) {
                collect(offenders, className, iface.getTypeName());
            }
            for (Field field : type.getDeclaredFields()) {
                collect(offenders, className, field.getGenericType().getTypeName());
            }
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                for (java.lang.reflect.Type parameter : constructor.getGenericParameterTypes()) {
                    collect(offenders, className, parameter.getTypeName());
                }
            }
            for (Method method : type.getDeclaredMethods()) {
                collect(offenders, className, method.getGenericReturnType().getTypeName());
                for (java.lang.reflect.Type parameter : method.getGenericParameterTypes()) {
                    collect(offenders, className, parameter.getTypeName());
                }
            }
        }
        assertThat(offenders).as("validation classes referencing the ai package").isEmpty();

        // Source-level check when the module sources are on disk (Maven runs tests from modules/api).
        Path sourceDir = Paths.get("src/main/java").resolve(VALIDATION_PACKAGE.replace('.', '/'));
        if (Files.isDirectory(sourceDir)) {
            try (Stream<Path> sources = Files.list(sourceDir)) {
                for (Path source : sources.filter(path -> path.toString().endsWith(".java")).toList()) {
                    assertThat(Files.readString(source)).as(source.toString()).doesNotContain(AI_PACKAGE);
                }
            }
        }
    }

    private static void collect(List<String> offenders, String className, String typeName) {
        if (typeName != null && typeName.contains(AI_PACKAGE)) {
            offenders.add(className + " -> " + typeName);
        }
    }
}
