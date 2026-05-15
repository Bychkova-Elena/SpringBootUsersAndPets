package bychkova.springBoot.usersAndPets.service;

import bychkova.springBoot.usersAndPets.exception.NotFoundException;
import bychkova.springBoot.usersAndPets.model.UpdateUserDto;
import bychkova.springBoot.usersAndPets.model.UserDto;
import bychkova.springBoot.usersAndPets.storage.LocalStorage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final LocalStorage storage;

    public UserService(LocalStorage storage) {
        this.storage = storage;
    }

    public ResponseEntity<UserDto> createUser(UserDto user) {
        UserDto createdUser = storage.addUserToUsersList(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    public ResponseEntity<UserDto> updateUser(Long id, UpdateUserDto user) {
        UserDto updatedUser = storage.getUserById(id);

        if (updatedUser == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        updatedUser.setName(user.getName());
        updatedUser.setEmail(user.getEmail());
        updatedUser.setAge(user.getAge());

        storage.putUserToUsersList(id, updatedUser);
        return ResponseEntity.ok(updatedUser);
    }

    public ResponseEntity<Void> deleteUser(Long id) {
        UserDto user = storage.getUserById(id);

        if (user == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        storage.removeUserFromUsersList(id);
        return ResponseEntity.noContent().build();
    }

    public ResponseEntity<UserDto> findUserById(Long id) {
        UserDto user = storage.getUserById(id);

        if (user == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        return ResponseEntity.ok(user);
    }
}
