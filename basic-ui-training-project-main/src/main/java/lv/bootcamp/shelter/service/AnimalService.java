package lv.bootcamp.shelter.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.form.AnimalForm;
import lv.bootcamp.shelter.model.AdoptionDetails;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.repository.AnimalRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for shelter animal management.
 * Delegates data storage to AnimalRepository.
 * Lombok generates the constructor for AnimalRepository injection.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnimalService {

    private static final String IMAGES_BASE_PATH = "/images/";
    private static final String ANIMAL_IMAGES_PATH = IMAGES_BASE_PATH + "animals/";
    private static final String FALLBACK_IMAGES_PATH = IMAGES_BASE_PATH + "fallback/";

    private final AnimalRepository animalRepository;

    /**
     * Returns all animals sorted by ID.
     */
    public List<AnimalResponse> findAll() {
        log.debug("Retrieving all animals..");
        return animalRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Returns a single animal by ID, or empty if not found.
     */
    public Optional<AnimalResponse> findById(Long id) {
        log.debug("Searching for an animal by ID: {}", id);
        return animalRepository.findById(id).map(this::toResponse);
    }

    /**
     * Returns all adopted animals, sorted by ID. Read-only, so it is a convenient way to
     * exercise ROLE_ADMIN-only authorization (e.g. with a JWT) without any side effects —
     * unlike {@code POST /api/animals}, calling this repeatedly does not create data.
     */
    public List<AnimalResponse> findAdopted() {
        log.debug("Retrieving adopted animals");
        return animalRepository.findAll().stream()
                .filter(animal -> animal.getStatus() == AnimalStatus.ADOPTED)
                .map(this::toResponse)
                .toList();
    }

    /**
     * Creates a new animal with status AVAILABLE and persists it.
     */
    public AnimalResponse create(AnimalCreateRequest request) {
        return createAnimal(
                request.name(),
                request.type(),
                request.breed(),
                request.age(),
                request.description(),
                request.imageUrl()
        );
    }

    /**
     * Creates a new animal from the server-rendered page form.
     */
    public AnimalResponse createFromForm(AnimalForm form) {
        return createAnimal(
                form.name(),
                form.type(),
                form.breed(),
                form.age(),
                form.description(),
                form.imageUrl()
        );
    }

    private AnimalResponse createAnimal(
            String name,
            AnimalType type,
            String breed,
            Integer age,
            String description,
            String imageUrl
    ) {
        long id = animalRepository.nextId();
        Animal animal = new Animal(
                id,
                name,
                type,
                breed,
                age,
                description,
                AnimalStatus.AVAILABLE,
                resolveImageUrl(imageUrl, type),
                null
        );
        AnimalResponse response = toResponse(animalRepository.save(animal));
        log.info("Animal {} created successfully", id);
        return response;
    }

    /**
     * Marks an animal as adopted by the given user.
     *
     * @throws IllegalStateException if the animal is already adopted
     */
    public Optional<AnimalResponse> adopt(Long id) {
        return animalRepository.findById(id).map(animal -> {
            if (animal.getStatus() == AnimalStatus.ADOPTED) {
                log.warn("Animal with id: {} is already adopted", id);
                throw new IllegalStateException("Animal %d is already adopted".formatted(id));
            }
            animal.setStatus(AnimalStatus.ADOPTED);
            animal.setAdoptionDetails(new AdoptionDetails(LocalDate.now()));
            AnimalResponse response = toResponse(animalRepository.save(animal));
            log.info("Animal with id: {} adopted successfully", id);
            return response;
        });
    }

    private String resolveImageUrl(String imageUrl, AnimalType type) {
        if (imageUrl == null || imageUrl.isBlank()) {
            return fallbackImageFor(type);
        }

        String trimmed = imageUrl.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("data:")) {
            return trimmed;
        }

        if (trimmed.startsWith("/")) {
            return trimmed;
        }

        return ANIMAL_IMAGES_PATH + sanitizeFilename(trimmed);
    }

    private String sanitizeFilename(String value) {
        String normalized = value.replace('\\', '/');
        int lastSlash = normalized.lastIndexOf('/');
        if (lastSlash >= 0) {
            return normalized.substring(lastSlash + 1);
        }
        return normalized;
    }

    private String fallbackImageFor(AnimalType type) {
        return switch (type) {
            case CAT -> FALLBACK_IMAGES_PATH + "fallback-cat.jpg";
            case DOG -> FALLBACK_IMAGES_PATH + "fallback-dog.jpg";
            case OTHER -> FALLBACK_IMAGES_PATH + "fallback-other.jpg";
        };
    }

    private AnimalResponse toResponse(Animal animal) {
        return new AnimalResponse(
                animal.getId(),
                animal.getName(),
                animal.getType(),
                animal.getBreed(),
                animal.getAge(),
                animal.getDescription(),
                animal.getStatus(),
                animal.getImageUrl(),
                adoptionNoteFor(animal)
        );
    }

    private String adoptionNoteFor(Animal animal) {
        AdoptionDetails details = animal.getAdoptionDetails();
        if (details == null) {
            return null;
        }
        return "adopted on %s".formatted(details.adoptionDate());
    }
}
