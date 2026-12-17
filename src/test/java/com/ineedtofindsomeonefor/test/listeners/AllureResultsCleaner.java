package com.ineedtofindsomeonefor.test.listeners;

import org.testng.IExecutionListener;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Properties;
import java.util.stream.Stream;

/** Starts each TestNG launch with fresh results and a short rolling Allure trend. */
public class AllureResultsCleaner implements IExecutionListener {
    private static final int MAX_PREVIOUS_TREND_RUNS = 1;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Override
    public void onExecutionStart() {
        Path resultsDirectory = Path.of(System.getProperty("allure.results.directory", "allure-results"))
                .toAbsolutePath().normalize();
        Path reportHistory = Path.of(System.getProperty("allure.report.directory", "allure-report"))
                .toAbsolutePath().normalize().resolve("history");

        try {
            clearDirectory(resultsDirectory);
            if (Files.isDirectory(reportHistory)) {
                copyDirectory(reportHistory, resultsDirectory.resolve("history"));
                trimTrendHistory(resultsDirectory.resolve("history"));
            }
            writeReportMetadata(resultsDirectory);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not prepare the Allure results directory: "
                    + resultsDirectory, exception);
        }
    }

    private void writeReportMetadata(Path resultsDirectory) throws IOException {
        Properties environment = new Properties();
        environment.setProperty("Project", "INeedToFindSomeoneForUIAutomation");
        environment.setProperty("Browser", System.getProperty("browser", "Chrome"));
        environment.setProperty("Base URL", System.getProperty("baseUrl", "https://test.ineedtofindsomeonefor.com"));
        environment.setProperty("Operating System", System.getProperty("os.name", "Unknown"));
        environment.setProperty("OS Version", System.getProperty("os.version", "Unknown"));
        environment.setProperty("Java Version", System.getProperty("java.version", "Unknown"));
        environment.setProperty("Java Vendor", System.getProperty("java.vendor", "Unknown"));
        try (var output = Files.newOutputStream(resultsDirectory.resolve("environment.properties"))) {
            environment.store(output, "Test execution environment");
        }

        String categories = "["
                + "{\"name\":\"Product defects\",\"matchedStatuses\":[\"failed\"],\"messageRegex\":\"(?s).*AssertionError.*\"},"
                + "{\"name\":\"Test or environment defects\",\"matchedStatuses\":[\"broken\"]}"
                + "]";
        Files.writeString(resultsDirectory.resolve("categories.json"), categories);

        String runTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String executor = "{"
                + "\"name\":\"Local machine\","
                + "\"type\":\"local\","
                + "\"buildName\":\"Local test run " + runTime + "\","
                + "\"reportName\":\"INeedToFindSomeoneForUIAutomation test report\""
                + "}";
        Files.writeString(resultsDirectory.resolve("executor.json"), executor);
    }

    private void clearDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            Files.createDirectories(directory);
            return;
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                if (!path.equals(directory)) {
                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private void trimTrendHistory(Path historyDirectory) throws IOException {
        try (Stream<Path> files = Files.list(historyDirectory)) {
            for (Path file : files.filter(path -> path.getFileName().toString().endsWith("-trend.json")).toList()) {
                JsonNode history = OBJECT_MAPPER.readTree(file);
                if (history == null || !history.isArray() || history.size() <= MAX_PREVIOUS_TREND_RUNS) {
                    continue;
                }

                ArrayNode recentHistory = OBJECT_MAPPER.createArrayNode();
                for (int index = 0; index < MAX_PREVIOUS_TREND_RUNS; index++) {
                    recentHistory.add(history.get(index));
                }
                OBJECT_MAPPER.writeValue(file, recentHistory);
            }
        }
    }

    private void copyDirectory(Path source, Path target) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path sourcePath : paths.toList()) {
                Path targetPath = target.resolve(source.relativize(sourcePath));
                if (Files.isDirectory(sourcePath)) {
                    Files.createDirectories(targetPath);
                } else {
                    Files.createDirectories(targetPath.getParent());
                    Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
