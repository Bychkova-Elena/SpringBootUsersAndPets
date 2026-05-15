package bychkova.springBoot.usersAndPets.controller;

import bychkova.springBoot.usersAndPets.model.PetDto;
import bychkova.springBoot.usersAndPets.model.UpdatePetDto;
import bychkova.springBoot.usersAndPets.service.PetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<PetDto> createPet(@Valid @RequestBody PetDto pet){
        return petService.createPet(pet);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @Valid @RequestBody UpdatePetDto pet){
        return petService.updatePet(id, pet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        return petService.deletePet(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPetById(@PathVariable Long id) {
        return petService.findPetById(id);
    }
}

