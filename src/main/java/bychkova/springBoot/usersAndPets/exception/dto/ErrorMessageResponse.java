package bychkova.springBoot.usersAndPets.exception.dto;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErrorMessageResponse(
        HttpStatus code,
        String message,
        String detailMessage,
        LocalDateTime timestamp
) {
}
