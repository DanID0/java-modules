package lv.bootcamp.shelter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.service.AnimalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for shelter animal endpoints.
 * Returns JSON — does not render HTML pages.
 */
@RequiredArgsConstructor
@Tag(name = "animals", description = "Manage the animal list")
@RestController
@RequestMapping("/api/animals")
public class AnimalApiController {

    private final AnimalService animalService;

    @GetMapping
    @Operation(summary = "List all animals", description = "Returns all registered shelter animals, regardless of adoption status.")
    @ApiResponse(responseCode = "200", description = "Animals retrieved successfully")
    @ApiResponse(
            responseCode = "302",
            description = "Unauthenticated - redirected to login page"
    )
    public List<AnimalResponse> findAll() {
        return animalService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Find animal by ID", description = "Retrieves a single animal using its unique identifier.")
    @ApiResponse(responseCode = "200", description = "Animal found")
    @ApiResponse(
            responseCode = "302",
            description = "Unauthenticated - redirected to login page"
    )
    @ApiResponse(responseCode = "404", description = "Animal not found")
    public ResponseEntity<AnimalResponse> findById(@Parameter(description = "Unique identifier of the animal")
                                                   @PathVariable Long id) {
        return animalService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Lists adopted animals.
     */
    @GetMapping("/adopted")
    @Operation(summary = "List adopted animals", description = "Returns only animals with an adopted status.")
    @ApiResponse(responseCode = "200", description = "Adopted animals retrieved successfully")
    @ApiResponse(
            responseCode = "302",
            description = "Unauthenticated - redirected to login page"
    )
    public List<AnimalResponse> findAdopted() {
        return animalService.findAdopted();
    }

    /**
     * Creates a new animal.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an animal", description = "Registers a new animal using the provided details.")
    @ApiResponse(responseCode = "201", description = "Animal created successfully")
    @ApiResponse(
            responseCode = "302",
            description = "Unauthenticated - redirected to login page"
    )
    @ApiResponse(
            responseCode = "403",
            description = "Forbidden - missing or invalid CSRF token"
    )
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    public AnimalResponse create(@RequestBody @Valid AnimalCreateRequest request) {
        return animalService.create(request);
    }

    /**
     * Adopts an animal
     */
    @PostMapping("/{id}/adopt")
    @Operation(summary = "Adopt an animal", description = "Changes the specified animal's status to adopted.")
    @ApiResponse(responseCode = "200", description = "Animal adopted successfully")
    @ApiResponse(
            responseCode = "302",
            description = "Unauthenticated - redirected to login page"
    )
    @ApiResponse(
            responseCode = "403",
            description = "Forbidden - missing or invalid CSRF token"
    )
    @ApiResponse(responseCode = "404", description = "Animal not found")
    @ApiResponse(responseCode = "409", description = "Animal is already adopted")
    public ResponseEntity<AnimalResponse> adopt(@Parameter(description = "Unique identifier of the animal")
                                                @PathVariable Long id) {
        return animalService.adopt(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleAlreadyAdopted(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
