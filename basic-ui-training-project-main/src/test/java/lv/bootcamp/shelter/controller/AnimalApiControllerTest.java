package lv.bootcamp.shelter.controller;

import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AnimalApiControllerTest {

    private AnimalService animalService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        animalService = mock(AnimalService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AnimalApiController(animalService))
                .build();
    }

    @Test
    void shouldReturnAllAnimals() throws Exception {
        when(animalService.findAll())
                .thenReturn(List.of(availableAnimal()));

        mockMvc.perform(get("/api/animals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Luna"));

        verify(animalService).findAll();
    }

    @Test
    void shouldReturnAnimalById() throws Exception {
        when(animalService.findById(1L))
                .thenReturn(Optional.of(availableAnimal()));

        mockMvc.perform(get("/api/animals/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Luna"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        verify(animalService).findById(1L);
    }

    @Test
    void shouldReturnNotFoundWhenAnimalDoesNotExist()
            throws Exception {

        when(animalService.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/animals/999"))
                .andExpect(status().isNotFound());

        verify(animalService).findById(999L);
    }

    @Test
    void shouldRejectMissingAnimalType() throws Exception {
        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Maksym",
                                    "age": 5
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldReturnAdoptedAnimals() throws Exception {
        when(animalService.findAdopted())
                .thenReturn(List.of(adoptedAnimal()));

        mockMvc.perform(get("/api/animals/adopted"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("ADOPTED"));

        verify(animalService).findAdopted();
    }

    @Test
    void shouldCreateAnimal() throws Exception {
        AnimalCreateRequest request = new AnimalCreateRequest(
                "Luna", AnimalType.CAT, "Siamese",
                3, "Friendly", "luna.jpg"
        );

        when(animalService.create(request))
                .thenReturn(availableAnimal());

        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Luna",
                                    "type": "CAT",
                                    "breed": "Siamese",
                                    "age": 3,
                                    "description": "Friendly",
                                    "imageUrl": "luna.jpg"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Luna"))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        verify(animalService).create(request);
    }

    @Test
    void shouldRejectBlankAnimalName() throws Exception {
        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "   ",
                                    "type": "CAT",
                                    "age": 3
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldRejectNegativeAge() throws Exception {
        mockMvc.perform(post("/api/animals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Luna",
                                    "type": "CAT",
                                    "age": -1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldAdoptAnimal() throws Exception {
        when(animalService.adopt(1L))
                .thenReturn(Optional.of(adoptedAnimal()));

        mockMvc.perform(post("/api/animals/1/adopt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ADOPTED"));

        verify(animalService).adopt(1L);
    }

    @Test
    void shouldReturnNotFoundWhenAdoptingMissingAnimal()
            throws Exception {

        when(animalService.adopt(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/api/animals/999/adopt"))
                .andExpect(status().isNotFound());

        verify(animalService).adopt(999L);
    }

    @Test
    void shouldReturnConflictWhenAnimalAlreadyAdopted()
            throws Exception {

        when(animalService.adopt(1L))
                .thenThrow(new IllegalStateException(
                        "Animal 1 is already adopted"
                ));

        mockMvc.perform(post("/api/animals/1/adopt"))
                .andExpect(status().isConflict())
                .andExpect(content().string(
                        "Animal 1 is already adopted"
                ));

        verify(animalService).adopt(1L);
    }

    private AnimalResponse availableAnimal() {
        return new AnimalResponse(
                1L, "Luna", AnimalType.CAT,
                "Siamese", 3, "Friendly",
                AnimalStatus.AVAILABLE,
                "/images/animals/luna.jpg", null
        );
    }

    private AnimalResponse adoptedAnimal() {
        return new AnimalResponse(
                1L, "Luna", AnimalType.CAT,
                "Siamese", 3, "Friendly",
                AnimalStatus.ADOPTED,
                "/images/animals/luna.jpg",
                "adopted on 2026-06-01"
        );
    }
}
