package com.grantcompliance.portal.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.grantcompliance.portal.controller.GrantSubmissionController;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * NFR-003: controllers reach rules, AI and database only through services (structural evidence, not runtime).
 * Case TC-NFR-001. Layer api.
 */
class ControllerLayeringTest {

    private static final String ROOT = "com.grantcompliance.portal.";
    private static final String CONTROLLER_PACKAGE = ROOT + "controller";
    private static final Set<String> FORBIDDEN = Set.of("validation", "ai", "repository", "entity");
    private static final Set<String> ALLOWED = Set.of("dto", "exception", "service", "controller");
    private static final Pattern PORTAL_TYPE = Pattern.compile("com\\.grantcompliance\\.portal\\.([a-z]+)\\.");

    // TC-NFR-001 | NFR-003 | BRD NFR-003 (Frontend -> Backend -> Validation Engine -> AI Services -> Database)
    @Test
    @DisplayName("TC-NFR-001 controller types reference only dto, exception and service of this application")
    void tcNfr001ControllersUseOnlyServices() throws IOException, URISyntaxException, ClassNotFoundException {
        Path classesRoot = Paths.get(
                GrantSubmissionController.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path packageDir = classesRoot.resolve(CONTROLLER_PACKAGE.replace('.', '/'));
        assertThat(packageDir).isDirectory();

        List<String> classNames = new ArrayList<>();
        try (Stream<Path> files = Files.list(packageDir)) {
            for (Path file : files.toList()) {
                String name = file.getFileName().toString();
                if (name.endsWith(".class")) {
                    classNames.add(CONTROLLER_PACKAGE + "." + name.substring(0, name.length() - ".class".length()));
                }
            }
        }
        // Guard against a vacuous pass: 4 controllers plus the exception handler.
        assertThat(classNames).hasSizeGreaterThanOrEqualTo(5);

        List<String> offenders = new ArrayList<>();
        for (String className : classNames) {
            Class<?> type = Class.forName(className, false, GrantSubmissionController.class.getClassLoader());
            check(offenders, className, String.valueOf(type.getGenericSuperclass()));
            for (Type iface : type.getGenericInterfaces()) {
                check(offenders, className, iface.getTypeName());
            }
            for (Field field : type.getDeclaredFields()) {
                check(offenders, className, field.getGenericType().getTypeName());
            }
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                for (Type parameter : constructor.getGenericParameterTypes()) {
                    check(offenders, className, parameter.getTypeName());
                }
            }
            for (Method method : type.getDeclaredMethods()) {
                check(offenders, className, method.getGenericReturnType().getTypeName());
                for (Type parameter : method.getGenericParameterTypes()) {
                    check(offenders, className, parameter.getTypeName());
                }
            }
        }
        assertThat(offenders)
                .as("controller classes referencing validation, ai, repository or entity types (or an unlisted layer)")
                .isEmpty();
    }

    private static void check(List<String> offenders, String className, String typeName) {
        Matcher matcher = PORTAL_TYPE.matcher(typeName == null ? "" : typeName);
        while (matcher.find()) {
            String layer = matcher.group(1);
            if (FORBIDDEN.contains(layer) || !ALLOWED.contains(layer)) {
                offenders.add(className + " -> " + typeName);
            }
        }
    }
}
