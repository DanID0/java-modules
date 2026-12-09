package lv.bootcamp.shelter.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lv.bootcamp.shelter.model.AnimalType;

/**
 * JSON request body for creating a new animal via the REST API.
 * Status is not included; all new animals start as AVAILABLE.
 */
public record AnimalCreateRequest(

        @Schema(description = "Name of an animal", example = "Joe")
        @NotBlank(message = "Name is required")
        String name,

        @Schema(description = "Type of an animal", example = "CAT")
        @NotNull(message = "Type is required")
        AnimalType type,

        @Schema(description = "Breed of an animal", example = "Siamese")
        String breed,

        @Schema(description = "Age of an animal (years)", example = "2")
        @Min(value = 0, message = "Age cannot be negative")
        Integer age,

        @Schema(description = "Description of an animal", example = "Very fluffy and big")
        String description,

        @Schema(description = "Image of an animal", example = "max.png")
        String imageUrl
) {
}