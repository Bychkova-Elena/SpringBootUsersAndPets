package bychkova.springBoot.usersAndPets.controller;

import bychkova.springBoot.usersAndPets.exception.NotFoundException;
import bychkova.springBoot.usersAndPets.model.PetDto;
import bychkova.springBoot.usersAndPets.model.UserDto;
import bychkova.springBoot.usersAndPets.service.PetService;
import bychkova.springBoot.usersAndPets.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Objects;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
public class PetControllerTest {

    @Autowired
    private UserService userService;
    @Autowired
    private PetService petService;
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void shouldSuccessCreateNewPet() throws Exception {
        // given
        var user = userService.createUser(new UserDto(
                null,
                "Pavel",
                "mail@mail.ru",
                25
        ));

        var pet = new PetDto(null, "Vasya", Objects.requireNonNull(user.getBody()).getId());
        String newPetDto = objectMapper.writeValueAsString(pet);

        // when & then
        var jsonResponse = mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newPetDto))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        var petDtoResponse = objectMapper.readValue(jsonResponse, PetDto.class);

        Assertions.assertEquals(pet.getName(), petDtoResponse.getName());
        Assertions.assertEquals(pet.getUserId(), petDtoResponse.getUserId());
        Assertions.assertNotNull(petDtoResponse.getId());
        Assertions.assertDoesNotThrow(() -> petService.findPetById(petDtoResponse.getId()));

        var userWithPet = userService.findUserById(user.getBody().getId());
        Assertions.assertEquals(1, Objects.requireNonNull(userWithPet.getBody()).getPets().size());
        Assertions.assertEquals(petDtoResponse.getId(), userWithPet.getBody().getPets().getFirst().getId());
    }

    @Test
    public void shouldThrowBadRequestWhenCreatePetAndPetsNameNotCorrect() throws Exception {
        // given
        var user = userService.createUser(new UserDto(
                null,
                "Pavel",
                "mail@mail.ru",
                25
        ));

        var pet = new PetDto(null, "", Objects.requireNonNull(user.getBody()).getId());
        String newPetDto = objectMapper.writeValueAsString(pet);

        // when & then
        mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newPetDto))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void shouldThrowBadRequestWhenCreatePetAndPetsUserIdIsNull() throws Exception {
        // given
        var pet = new PetDto(null, "Vasya", null);
        String newPetDto = objectMapper.writeValueAsString(pet);

        // when & then
        mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newPetDto))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void shouldThrowNotFoundWhenCreatePetAndPetsUserIdNotFound() throws Exception {
        // given
        var pet = new PetDto(null, "Vasya", 3L);
        String newPetDto = objectMapper.writeValueAsString(pet);

        // when & then
        mockMvc.perform(post("/api/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newPetDto))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldSuccessDeletePet() throws Exception {
        // given
        var user = userService.createUser(new UserDto(
                null,
                "Pavel",
                "mail@mail.ru",
                25
        )).getBody();

        var pet = petService.createPet(new PetDto(
                null,
                "Vasya",
                Objects.requireNonNull(user).getId()
        )).getBody();

        // when & then
        mockMvc.perform(delete("/api/pets/{id}", Objects.requireNonNull(pet).getId()))
                .andExpect(status().isNoContent());

        Assertions.assertThrows(NotFoundException.class,
                () -> petService.findPetById(pet.getId()));
    }

    @Test
    public void shouldThrowNotFoundWhenDeletePetAndPetIdNotFound() throws Exception {
        // when & then
        mockMvc.perform(delete("/api/pets/{id}",12L))
                .andExpect(status().isNotFound());
    }
}
