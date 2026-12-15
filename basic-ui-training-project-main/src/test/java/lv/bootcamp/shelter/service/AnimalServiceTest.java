package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.form.AnimalForm;
import lv.bootcamp.shelter.model.AdoptionDetails;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.repository.AnimalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AnimalServiceTest {

    private AnimalRepository animalRepository;
    private AnimalService animalService;

    @BeforeEach
    void setUp() {
        animalRepository = mock(AnimalRepository.class);
        animalService = new AnimalService(animalRepository);
    }

    @Test
    void shouldReturnAllAnimals() {
        Animal luna = availableAnimal();
        Animal max = adoptedAnimal();

        when(animalRepository.findAll())
                .thenReturn(List.of(luna, max));

        List<AnimalResponse> result = animalService.findAll();

        assertThat(result).containsExactly(
                new AnimalResponse(1L, "Luna", AnimalType.CAT,
                        "Siamese", 3, "Friendly",
                        AnimalStatus.AVAILABLE,
                        "/images/animals/luna.jpg", null),
                new AnimalResponse(2L, "Max", AnimalType.DOG,
                        "Shepherd", 5, "Playful",
                        AnimalStatus.ADOPTED, null,
                        "adopted on 2026-06-01")
        );

        verify(animalRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoAnimalsExist() {
        when(animalRepository.findAll())
                .thenReturn(List.of());

        assertThat(animalService.findAll()).isEmpty();
    }

    @Test
    void shouldReturnAnimalById() {
        when(animalRepository.findById(1L))
                .thenReturn(Optional.of(availableAnimal()));

        Optional<AnimalResponse> result =
                animalService.findById(1L);

        assertThat(result).contains(
                new AnimalResponse(1L, "Luna", AnimalType.CAT,
                        "Siamese", 3, "Friendly",
                        AnimalStatus.AVAILABLE,
                        "/images/animals/luna.jpg", null)
        );

        verify(animalRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyOptionalWhenAnimalNotFound() {
        when(animalRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThat(animalService.findById(999L)).isEmpty();
    }

    @Test
    void shouldReturnOnlyAdoptedAnimals() {
        when(animalRepository.findAll())
                .thenReturn(List.of(
                        availableAnimal(),
                        adoptedAnimal()
                ));

        List<AnimalResponse> result =
                animalService.findAdopted();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo(2L);
        assertThat(result.getFirst().status())
                .isEqualTo(AnimalStatus.ADOPTED);
        assertThat(result.getFirst().adoptionNote())
                .isEqualTo("adopted on 2026-06-01");
    }

    @Test
    void shouldCreateAnimalWithAvailableStatus() {
        AnimalCreateRequest request = new AnimalCreateRequest(
                "Luna", AnimalType.CAT, "Siamese",
                3, "Friendly", "luna.jpg"
        );

        when(animalRepository.nextId()).thenReturn(7L);

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AnimalResponse result = animalService.create(request);

        assertThat(result).isEqualTo(
                new AnimalResponse(7L, "Luna", AnimalType.CAT,
                        "Siamese", 3, "Friendly",
                        AnimalStatus.AVAILABLE,
                        "/images/animals/luna.jpg", null)
        );

        verify(animalRepository).nextId();
        verify(animalRepository).save(any(Animal.class));
    }

    @Test
    void shouldCreateAnimalFromForm() {
        AnimalForm form = new AnimalForm(
                "Max", AnimalType.DOG, "Shepherd",
                5, "Playful", "max.jpg"
        );

        when(animalRepository.nextId()).thenReturn(8L);

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AnimalResponse result =
                animalService.createFromForm(form);

        assertThat(result).isEqualTo(
                new AnimalResponse(8L, "Max", AnimalType.DOG,
                        "Shepherd", 5, "Playful",
                        AnimalStatus.AVAILABLE,
                        "/images/animals/max.jpg", null)
        );

        verify(animalRepository).nextId();
        verify(animalRepository).save(any(Animal.class));
    }

    @Test
    void shouldAdoptAvailableAnimal() {
        Animal animal = availableAnimal();

        when(animalRepository.findById(1L))
                .thenReturn(Optional.of(animal));

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDate before = LocalDate.now();

        Optional<AnimalResponse> result =
                animalService.adopt(1L);

        assertThat(result).isPresent();

        assertThat(result.orElseThrow().status())
                .isEqualTo(AnimalStatus.ADOPTED);

        assertThat(animal.getStatus())
                .isEqualTo(AnimalStatus.ADOPTED);

        assertThat(animal.getAdoptionDetails()).isNotNull();

        LocalDate adoptionDate =
                animal.getAdoptionDetails().adoptionDate();

        assertThat(adoptionDate)
                .isBetween(before, LocalDate.now());

        assertThat(result.orElseThrow().adoptionNote())
                .isEqualTo("adopted on " + adoptionDate);

        verify(animalRepository).save(animal);
    }

    @Test
    void shouldRejectAlreadyAdoptedAnimal() {
        when(animalRepository.findById(2L))
                .thenReturn(Optional.of(adoptedAnimal()));

        assertThatThrownBy(() -> animalService.adopt(2L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Animal 2 is already adopted");

        verify(animalRepository, never())
                .save(any(Animal.class));
    }

    @Test
    void shouldReturnEmptyOptionalWhenAdoptingMissingAnimal() {
        when(animalRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThat(animalService.adopt(999L)).isEmpty();

        verify(animalRepository, never())
                .save(any(Animal.class));
    }

    @ParameterizedTest
    @CsvSource({
            "CAT, /images/fallback/fallback-cat.jpg",
            "DOG, /images/fallback/fallback-dog.jpg",
            "OTHER, /images/fallback/fallback-other.jpg"
    })
    void shouldUseFallbackImageWhenImageIsMissing(
            AnimalType type, String expectedPath
    ) {
        when(animalRepository.nextId()).thenReturn(7L);

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AnimalResponse result = animalService.create(
                new AnimalCreateRequest(
                        "Pet", type, null, 2, null, null
                )
        );

        assertThat(result.imageUrl()).isEqualTo(expectedPath);
    }

    @Test
    void shouldUseFallbackImageWhenImageIsBlank() {
        when(animalRepository.nextId()).thenReturn(7L);

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AnimalResponse result = animalService.create(
                new AnimalCreateRequest(
                        "Luna", AnimalType.CAT,
                        null, 2, null, "   "
                )
        );

        assertThat(result.imageUrl())
                .isEqualTo("/images/fallback/fallback-cat.jpg");
    }

    @ParameterizedTest
    @CsvSource({
            "luna.jpg, /images/animals/luna.jpg",
            "folder/luna.jpg, /images/animals/luna.jpg",
            "'  luna.jpg  ', /images/animals/luna.jpg",
            "https://example.com/luna.jpg, https://example.com/luna.jpg",
            "http://example.com/luna.jpg, http://example.com/luna.jpg",
            "/images/custom/luna.jpg, /images/custom/luna.jpg"
    })
    void shouldResolveImagePath(String image, String expectedPath) {
        when(animalRepository.nextId()).thenReturn(7L);

        when(animalRepository.save(any(Animal.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AnimalResponse result = animalService.create(
                new AnimalCreateRequest(
                        "Luna", AnimalType.CAT,
                        null, 2, null, image
                )
        );

        assertThat(result.imageUrl()).isEqualTo(expectedPath);
    }

    private Animal availableAnimal() {
        return new Animal(
                1L, "Luna", AnimalType.CAT,
                "Siamese", 3, "Friendly",
                AnimalStatus.AVAILABLE,
                "/images/animals/luna.jpg", null
        );
    }

    private Animal adoptedAnimal() {
        return new Animal(
                2L, "Max", AnimalType.DOG,
                "Shepherd", 5, "Playful",
                AnimalStatus.ADOPTED, null,
                new AdoptionDetails(LocalDate.of(2026, 6, 1))
        );
    }
}