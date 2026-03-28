package com.example;

import io.micronaut.context.ApplicationContext;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Demonstrates the Micronaut "Recursive update" bug in RefreshScope.
 *
 * The bug: RefreshScope.getOrCreate() uses ConcurrentHashMap.computeIfAbsent()
 * to cache scoped beans. When a @Refreshable bean's @PostConstruct calls a method
 * on another @Refreshable dependency, it triggers a nested computeIfAbsent() on
 * the same ConcurrentHashMap. If the two BeanIdentifier keys hash to the same
 * bucket, ConcurrentHashMap throws IllegalStateException: Recursive update.
 *
 * The collision depends on JVM-specific Object.hashCode() seeds, so each child
 * JVM process may or may not hit it. With 3 @Refreshable beans (A->B->C) and
 * ConcurrentHashMap capacity 10 (table size 16), the collision probability per
 * JVM is ~18%. Over 30 JVM runs: ~99.7% chance of at least one failure.
 */
class RecursiveUpdateTest {

    @Test
    void demonstrateRecursiveUpdateBug() throws Exception {
        String classpath = System.getProperty("java.class.path");
        String javaHome = System.getProperty("java.home");
        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";

        int attempts = 30;
        int recursiveUpdateCount = 0;

        for (int i = 0; i < attempts; i++) {
            ProcessBuilder pb = new ProcessBuilder(
                javaBin, "-cp", classpath, "com.example.ContextStarter"
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();

            String output;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                output = reader.lines().collect(Collectors.joining("\n"));
            }

            int exitCode = process.waitFor();

            if (exitCode == 42) {
                recursiveUpdateCount++;
            }
        }

        System.out.println(recursiveUpdateCount + " / " + attempts + " JVM runs hit 'Recursive update'");

        assertTrue(recursiveUpdateCount > 0,
            "Expected at least one 'Recursive update' failure in " + attempts + " child JVM runs.");
    }
}
