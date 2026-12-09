package lv.bootcamp.shelter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;

public record AnimalResponse(
        @Schema(description = "Unique identifier of the animal", example = "123")
        Long id,
        @Schema(description = "Name of an animal", example = "max")
        String name,
        @Schema(description = "Type of an animal", example = "DOG")
        AnimalType type,
        @Schema(description = "Breed of an animal", example = "German Shepherd")
        String breed,
        @Schema(description = "Age of the animal in years", example = "5")
        Integer age,
        @Schema(description = "Description of an animal", example = "Very funny")
        String description,
        @Schema(description = "Adoption status", example = "ADOPTED")
        AnimalStatus status,
        @Schema(description = "URL or path to the animal's image", example = "/images/animals/max.png")
        String imageUrl,
        @Schema(description = "Adoption date information, or null if not adopted", example = "adopted on 2026-06-01")
        String adoptionNote
) {
}
