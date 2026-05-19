package bychkova.springBoot.usersAndPets.model;

import jakarta.validation.constraints.NotBlank;

public class UpdatePetDto {
    @NotBlank
    private String name;

    public UpdatePetDto(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
