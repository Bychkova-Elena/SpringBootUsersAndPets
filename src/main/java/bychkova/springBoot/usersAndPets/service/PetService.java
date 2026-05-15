package bychkova.springBoot.usersAndPets.service;

import bychkova.springBoot.usersAndPets.exception.NotFoundException;
import bychkova.springBoot.usersAndPets.model.PetDto;
import bychkova.springBoot.usersAndPets.model.UpdatePetDto;
import bychkova.springBoot.usersAndPets.model.UserDto;
import bychkova.springBoot.usersAndPets.storage.LocalStorage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class PetService {
    private final LocalStorage storage;

    public PetService(LocalStorage storage) {
        this.storage = storage;
    }

    public ResponseEntity<PetDto> createPet(PetDto pet) {
        Long userId = pet.getUserId();
        UserDto user = storage.getUserById(userId);

        if (user == null) {
            throw new NotFoundException("User with id " + userId + " not found");
        }

        PetDto createdPet = storage.addPetToPetsList(pet);
        storage.addPetToUsersPetList(createdPet);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdPet);
    }

    public ResponseEntity<PetDto> updatePet(Long id, UpdatePetDto pet) {
        PetDto updatedPet = storage.getPetById(id);

        if (updatedPet == null) {
            throw new NotFoundException("Pet with id " + id + " not found");
        }

        updatedPet.setName(pet.getName());
        storage.putPetToUsersPetListAndToPetsList(id, updatedPet);
        return ResponseEntity.ok(updatedPet);
    }

    public ResponseEntity<Void> deletePet(Long id) {
        PetDto pet = storage.getPetById(id);

        if (pet == null) {
            throw new NotFoundException("Pet with id " + id + " not found");
        }

        storage.removePetFromPetsList(id);
        storage.removePetFromUsersPetList(pet);

        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<PetDto> findPetById(Long id) {
        PetDto pet = storage.getPetById(id);

        if (pet == null) {
            throw new NotFoundException("Pet with id " + id + " not found");
        }

        return ResponseEntity.ok(pet);
    }
}
