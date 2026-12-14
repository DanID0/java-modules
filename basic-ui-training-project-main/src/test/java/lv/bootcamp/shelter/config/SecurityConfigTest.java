package lv.bootcamp.shelter.config;

import lv.bootcamp.shelter.controller.AnimalApiController;
import lv.bootcamp.shelter.dto.AnimalCreateRequest;
import lv.bootcamp.shelter.dto.AnimalResponse;
import lv.bootcamp.shelter.model.AnimalStatus;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AnimalApiController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnimalService animalService;

    @Test
    void shouldRedirectUnauthenticatedUserToLogin() throws Exception {
        mockMvc.perform(get("/api/animals"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrlPattern("**/login"));

        verifyNoInteractions(animalService);
    }

    @Test
    @WithMockUser
    void shouldAllowAuthenticatedUserToRetrieveAnimals() throws Exception {

        when(animalService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/animals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(animalService).findAll();
    }

    @Test
    @WithMockUser
    void shouldRejectPostWithoutCsrfToken() throws Exception {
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
                .andExpect(status().isForbidden());

        verifyNoInteractions(animalService);

    }

    @Test
    @WithMockUser
    void shouldRejectPostWithInvalidCsrfToken() throws Exception {

        mockMvc.perform(post("/api/animals")
                        .with(csrf().asHeader().useInvalidToken())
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

                .andExpect(status().isForbidden());
        verifyNoInteractions(animalService);

    }

    @Test
    @WithMockUser
    void shouldAllowPostWithValidCsrfToken() throws Exception {
        AnimalCreateRequest animalCreateRequest = new AnimalCreateRequest(
                "Luna", AnimalType.CAT, "Siamese",
                3, "Friendly", "luna.jpg"
        );
        AnimalResponse response = new AnimalResponse(
                1L, "Luna", AnimalType.CAT,
                "Siamese", 3, "Friendly",
                AnimalStatus.AVAILABLE,
                "/images/animals/luna.jpg", null
        );
        when(animalService.create(animalCreateRequest)).thenReturn(response);
        mockMvc.perform(post("/api/animals")
                        .with(csrf())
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
                .andExpect(jsonPath("$.name").value("Luna"));
        verify(animalService).create(animalCreateRequest);

    }
}