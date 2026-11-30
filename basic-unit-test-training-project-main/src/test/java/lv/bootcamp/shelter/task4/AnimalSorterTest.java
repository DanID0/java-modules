package lv.bootcamp.shelter.task4;

import lv.bootcamp.shelter.model.Animal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Task 4: Collection and sorting tests
 * <p>
 * Practice:
 * - AssertJ list assertions (extracting, containsExactly)
 * - Testing sort order
 * - Testing null/empty input handling
 * <p>
 * Instructions:
 * Write tests for AnimalSorter. Use AssertJ's extracting() and containsExactly()
 * to verify the order of results.
 */
@DisplayName("AnimalSorter")
class AnimalSorterTest {

    private AnimalSorter sorter;

    private Animal buddy;
    private Animal luna;
    private Animal max;
    private Animal bella;

    @BeforeEach
    void setUp() {
        sorter = new AnimalSorter();
        buddy = new Animal("Buddy", "Dog", 3, true, LocalDate.of(2026, 1, 15));
        luna = new Animal("Luna", "Cat", 2, true, LocalDate.of(2026, 1, 10));
        max = new Animal("Max", "Dog", 5, false, LocalDate.of(2026, 1, 20));
        bella = new Animal("Bella", "Cat", 1, true, LocalDate.of(2026, 1, 5));
    }

    // --- sortByAge ---

    @Test
    @DisplayName("sortByAge: returns animals ordered youngest to oldest")
    void shouldSortByAgeAscending() {
        List<Animal> result = sorter.sortByAge(List.of(buddy, luna, max, bella));
        assertThat(result)
                .extracting(Animal::getName)
                .containsExactly("Bella", "Luna", "Buddy", "Max");
    }

    @Test
    @DisplayName("sortByAge: returns empty list for null input")
    void shouldReturnEmptyForNullInput() {
        List<Animal> result = sorter.sortByAge(null);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("sortByAge: returns empty list for empty input")
    void shouldReturnEmptyForEmptyInput() {
        List<Animal> result = sorter.sortByAge(List.of());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("sortByAge: does not modify the original list")
    void shouldNotModifyOriginalList() {
        List<Animal> originallist = new ArrayList<>(List.of(buddy, luna, max, bella));
        sorter.sortByAge(originallist);
        assertThat(originallist)
                .extracting(Animal::getName)
                .containsExactly("Buddy", "Luna", "Max", "Bella");
    }

    // --- sortByName ---

    @Test
    @DisplayName("sortByName: returns animals in alphabetical order")
    void shouldSortByNameAlphabetically() {
        List<Animal> originallist = new ArrayList<>(List.of(buddy, luna, max, bella));
        originallist = sorter.sortByName(originallist);
        assertThat(originallist)
                .extracting(Animal::getName)
                .containsExactly("Bella", "Buddy", "Luna", "Max");
    }

    @Test
    @DisplayName("sortByName: is case-insensitive")
    void shouldSortNamesCaseInsensitively() {
        Animal zebra = new Animal("zebra", "Dog", 3, true, LocalDate.now());
        Animal alpha = new Animal("Alpha", "Cat", 2, true, LocalDate.now());
        Animal buddy = new Animal("bUDdy", "Dog", 4, false, LocalDate.now());
        List<Animal> originallist = new ArrayList<>(List.of(buddy, alpha, zebra));
        originallist = sorter.sortByName(originallist);

        assertThat(originallist)
                .extracting(Animal::getName)
                .containsExactly("Alpha", "bUDdy", "zebra");

    }

    // --- sortByIntakeDate ---

    @Test
    @DisplayName("sortByIntakeDate: returns animals from earliest to latest")
    void shouldSortByIntakeDateAscending() {
        List<Animal> originallist = new ArrayList<>(List.of(buddy, luna, max, bella));
        originallist = sorter.sortByIntakeDate(originallist);
        assertThat(originallist)
                .extracting(Animal::getName)
                .containsExactly("Bella", "Luna", "Buddy", "Max");
        // TODO: Call sorter.sortByIntakeDate with [buddy, luna, max, bella]
        // TODO: Verify order by date: bella (Jan 5), luna (Jan 10), buddy (Jan 15), max (Jan 20)
    }

    // --- sortBySpeciesThenAgeDescending ---

    @Test
    @DisplayName("sortBySpeciesThenAgeDescending: groups by species then orders by age desc")
    void shouldSortBySpeciesThenAgeDesc() {
        List<Animal> originallist = new ArrayList<>(List.of(buddy, luna, max, bella));
        originallist = sorter.sortBySpeciesThenAgeDescending(originallist);
        assertThat(originallist)
                .extracting(Animal::getName)
                .containsExactly("Luna", "Bella", "Max", "Buddy");
        // TODO: Call sorter.sortBySpeciesThenAgeDescending with [buddy, luna, max, bella]
        // TODO: Expected order: Cat group (Luna age 2, Bella age 1), Dog group (Max age 5, Buddy age 3)
        // TODO: Verify with extracting(Animal::getName).containsExactly(...)
    }
}
