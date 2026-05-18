package bychkova.springBoot.usersAndPets.storage;

import bychkova.springBoot.usersAndPets.model.PetDto;
import bychkova.springBoot.usersAndPets.model.UserDto;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class LocalStorage {
    private final Map<Long, UserDto> users = new HashMap<>();
    private final AtomicLong nextUserId = new AtomicLong();

    private final Map<Long, PetDto> pets = new HashMap<>();
    private final AtomicLong nextPetId = new AtomicLong();

    public UserDto addUserToUsersList(UserDto user) {
        UserDto newUser = new UserDto(
                nextUserId.incrementAndGet(),
                user.getName(),
                user.getEmail(),
                user.getAge()
        );
        users.put(newUser.getId(), newUser);

        return newUser;
    }

    public UserDto getUserById(Long id) {
        return users.get(id);
    }

    public void putUserToUsersList(Long id, UserDto user) {
        users.put(id, user);
    }

    public void removeUserFromUsersList(Long id) {
        users.remove(id);
    }

    public PetDto addPetToPetsList(PetDto pet) {
        PetDto newPet = new PetDto(
                nextPetId.incrementAndGet(),
                pet.getName(),
                pet.getUserId()
        );
        pets.put(newPet.getId(), newPet);

        return newPet;
    }

    public void addPetToUsersPetList(PetDto pet) {
        UserDto user = users.get(pet.getUserId());
        List<PetDto> usersPetList = user.getPets();
        usersPetList.add(pet);
        user.setPets(usersPetList);
    }

    public PetDto getPetById(Long id) {
        return pets.get(id);
    }

    public void putPetToUsersPetListAndToPetsList(Long id, PetDto pet) {
        PetDto oldPet = pets.get(id);

        UserDto user = users.get(pet.getUserId());
        List<PetDto> usersPetList = user.getPets();
        usersPetList.remove(oldPet);
        usersPetList.add(pet);
        user.setPets(usersPetList);

        pets.put(id, pet);
    }

    public void removePetFromPetsList(Long id) {
        pets.remove(id);
    }

    public void removePetFromUsersPetList(PetDto pet) {
        UserDto user = users.get(pet.getUserId());
        List<PetDto> usersPetList = user.getPets();
        usersPetList.remove(pet);
        user.setPets(usersPetList);
    }
}
