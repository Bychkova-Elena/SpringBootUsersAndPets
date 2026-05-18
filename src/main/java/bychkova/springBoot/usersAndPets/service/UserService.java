package bychkova.springBoot.usersAndPets.service;

import bychkova.springBoot.usersAndPets.exception.NotFoundException;
import bychkova.springBoot.usersAndPets.model.UpdateUserDto;
import bychkova.springBoot.usersAndPets.model.UserDto;
import bychkova.springBoot.usersAndPets.storage.LocalStorage;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final LocalStorage storage;

    public UserService(LocalStorage storage) {
        this.storage = storage;
    }

    public UserDto createUser(UserDto user) {

        return storage.addUserToUsersList(user);
    }

    public UserDto updateUser(Long id, UpdateUserDto user) {
        UserDto updatedUser = storage.getUserById(id);

        if (updatedUser == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        updatedUser.setName(user.getName());
        updatedUser.setEmail(user.getEmail());
        updatedUser.setAge(user.getAge());

        storage.putUserToUsersList(id, updatedUser);
        return updatedUser;
    }

    public void deleteUser(Long id) {
        UserDto user = storage.getUserById(id);

        if (user == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        storage.removeUserFromUsersList(id);
    }

    public UserDto findUserById(Long id) {
        UserDto user = storage.getUserById(id);

        if (user == null) {
            throw new NotFoundException("User with id " + id + " not found");
        }

        return user;
    }
}
