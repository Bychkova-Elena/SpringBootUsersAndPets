package bychkova.springBoot.usersAndPets.controller;

import bychkova.springBoot.usersAndPets.model.UserDto;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
public class UserControllerTest {

    @Autowired
    private UserService userService;
    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    public void shouldSuccessCreateNewUser() throws Exception {
        // given
        UserDto user = new UserDto(
                null,
                "lena",
                "lena@gmail.com",
                20
        );

        // when & then
        var jsonResponse = mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto createdUser = objectMapper.readValue(jsonResponse, UserDto.class);

        Assertions.assertNotNull(createdUser.getId());
        Assertions.assertEquals(user.getName(), createdUser.getName());
        Assertions.assertEquals(user.getEmail(), createdUser.getEmail());
        Assertions.assertEquals(user.getAge(), createdUser.getAge());
        Assertions.assertEquals(0, createdUser.getPets().size());
    }

    @Test
    public void shouldThrowBadRequestWhenCreateUserAndUserNameNotCorrect() throws Exception {
        // given
        UserDto user = new UserDto(
                null,
                "",
                "lena@gmail.com",
                20
        );

        // when & then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation error"))
                .andExpect(jsonPath("$.detailMessage").value("name: must not be blank"));
    }

    @Test
    public void shouldThrowBadRequestWhenCreateUserAndUsersEmailNotCorrect() throws Exception {
        // given
        UserDto user = new UserDto(
                null,
                "lena",
                "lena",
                20
        );

        // when & then
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation error"))
                .andExpect(jsonPath("$.detailMessage").value("email: must be a well-formed email address"));
    }

    @Test
    public void shouldSuccessGetUserById() throws Exception {
        // given
        UserDto user = new UserDto(
                null,
                "lena",
                "lena",
                20
        );

        UserDto createdUser = userService.createUser(user).getBody();

        // when & then
        var jsonResponse = mockMvc.perform(get(
                "/api/users/{id}",
                        Objects.requireNonNull(createdUser).getId()
                )).andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        UserDto userFromResponse = objectMapper.readValue(jsonResponse, UserDto.class);

        Assertions.assertEquals(user.getName(), userFromResponse.getName());
        Assertions.assertEquals(user.getEmail(), userFromResponse.getEmail());
        Assertions.assertEquals(user.getAge(), userFromResponse.getAge());
    }

    @Test
    public void shouldNotFoundStatusWhenGetUserByIdAndUserIdDoesntExist() throws Exception {
        // when & then
        mockMvc.perform(get("/api/users/{id}", 12L))
                .andExpect(status().isNotFound());
    }
}
