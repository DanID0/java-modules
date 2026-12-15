package lv.bootcamp.shelter.controller;

import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.form.AnimalForm;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AnimalPageControllerTest {

    private AnimalService animalService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        animalService = mock(AnimalService.class);
        InternalResourceViewResolver viewResolver =
                new InternalResourceViewResolver();

        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders
                .standaloneSetup(new AnimalPageController(animalService))
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void shouldReturnHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldReturnAnimalsPageWithAnimals() throws Exception {
        List<AnimalResponse> animals = List.of(availableAnimal());

        when(animalService.findAll()).thenReturn(animals);

        mockMvc.perform(get("/animals"))
                .andExpect(status().isOk())
                .andExpect(view().name("animals"))
                .andExpect(model().attribute("animals", animals));

        verify(animalService).findAll();
    }

    @Test
    void shouldReturnNewAnimalForm() throws Exception {
        mockMvc.perform(get("/animals/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("animals-new"))
                .andExpect(model().attribute(
                        "form", instanceOf(AnimalForm.class)
                ));

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldCreateAnimalAndRedirect() throws Exception {
        AnimalForm form = new AnimalForm(
                "Luna", AnimalType.CAT, "Siamese",
                3, "Friendly", "luna.jpg"
        );

        when(animalService.createFromForm(form))
                .thenReturn(availableAnimal());

        mockMvc.perform(post("/animals")
                        .param("name", "Luna")
                        .param("type", "CAT")
                        .param("breed", "Siamese")
                        .param("age", "3")
                        .param("description", "Friendly")
                        .param("imageUrl", "luna.jpg"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/animals"));

        verify(animalService).createFromForm(form);
    }

    @Test
    void shouldReturnFormWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/animals")
                        .param("name", "   ")
                        .param("type", "CAT")
                        .param("age", "3"))
                .andExpect(status().isOk())
                .andExpect(view().name("animals-new"))
                .andExpect(model().attributeHasFieldErrors(
                        "form", "name"
                ));

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldReturnValidationErrorWhenTypeIsMissing() throws Exception {
        mockMvc.perform(post("/animals")
                        .param("name", "Maksym")
                        .param("type", "")
                        .param("age", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("animals-new"))
                .andExpect(model().attributeHasFieldErrors("form", "type"));

        verifyNoInteractions(animalService);
    }

    @Test
    void shouldReturnLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login-page"));

        verifyNoInteractions(animalService);
    }

    private AnimalResponse availableAnimal() {
        return new AnimalResponse(
                1L, "Luna", AnimalType.CAT,
                "Siamese", 3, "Friendly",
                AnimalStatus.AVAILABLE,
                "/images/animals/luna.jpg", null
        );
    }
}