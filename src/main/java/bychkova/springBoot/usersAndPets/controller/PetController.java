package bychkova.springBoot.usersAndPets.controller;

import bychkova.springBoot.usersAndPets.model.PetDto;
import bychkova.springBoot.usersAndPets.model.UpdatePetDto;
import bychkova.springBoot.usersAndPets.service.PetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<PetDto> createPet(@Valid @RequestBody PetDto pet){
        PetDto createdPet = petService.createPet(pet);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdPet);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @Valid @RequestBody UpdatePetDto pet){
        PetDto updatedPet = petService.updatePet(id, pet);

        return ResponseEntity.ok(updatedPet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        petService.deletePet(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPetById(@PathVariable Long id) {
        PetDto pet = petService.findPetById(id);

        return ResponseEntity.ok(pet);
    }
}

