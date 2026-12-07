package lv.bootcamp.shelter.stretch;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Stretch goal: Testing file output
 * <p>
 * Practice:
 * - Writing to temp files and reading them back
 * - String content assertions
 * - Cleanup with Files.deleteIfExists
 * <p>
 * Instructions:
 * These tests verify that AnimalReportWriter produces correct output.
 * This task is optional — attempt it after completing tasks 1–6.
 */
@DisplayName("AnimalReportWriter (stretch)")
class AnimalReportWriterTest {
    private final AnimalReportWriter writer = new AnimalReportWriter();
    private final List<Animal> animals = List.of(
            new Animal("Buddy", "Dog", 3, true, LocalDate.of(2026, 1, 15)),
            new Animal("Luna", "Cat", 2, true, LocalDate.of(2026, 1, 10)),
            new Animal("Max", "Dog", 5, false, LocalDate.of(2026, 1, 20))
    );

    private String generateReport() throws IOException {
        Path output = Files.createTempFile("report-test", ".txt");
        try {
            writer.writeReport(animals, output);
            return Files.readString(output, StandardCharsets.UTF_8);
        } finally {
            Files.deleteIfExists(output);
        }
    }

    @Test
    @DisplayName("writes report file that contains total count")
    void shouldWriteTotalCount() throws IOException {
        String content = generateReport();
        assertThat(content).contains("Total animals: 3");
    }

    @Test
    @DisplayName("writes per-species breakdown in alphabetical order")
    void shouldWriteSpeciesBreakdown() throws IOException {
        String content = generateReport();
        assertThat(content).containsSubsequence("Cat: 1 total, 1 vaccinated", "Dog: 2 total, 1 vaccinated");
    }

    @Test
    @DisplayName("writes oldest animal per species")
    void shouldWriteOldestPerSpecies() throws IOException {
        String content = generateReport();
        assertThat(content).contains("Dog: Max (age 5)");
    }

    @Test
    @DisplayName("verifies the grouped report content using streams")
    void shouldVerifyGroupedReportContentUsingStreams() throws IOException {
        String content = generateReport();
        List<String> speciesBreakdown = content.lines()
                .filter(line -> line.contains(" total, "))
                .toList();

        assertThat(speciesBreakdown).containsExactly(
                "Cat: 1 total, 1 vaccinated",
                "Dog: 2 total, 1 vaccinated"
        );
    }

    @Test
    @DisplayName("verifies report writing and content using Mockito spy")
    void shouldTestWithSpy() throws IOException {
        AnimalReportWriter writerSpy = spy(new AnimalReportWriter());
        Path output = Files.createTempFile("spy-test", ".txt");
        try {
            writerSpy.writeReport(animals, output);
            verify(writerSpy, times(1)).writeReport(animals, output);
            String content = Files.readString(output, StandardCharsets.UTF_8);
            assertThat(content).contains("Total animals: 3");
        } finally {
            Files.deleteIfExists(output);
        }

    }
}
