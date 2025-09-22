package com.example.bankcards.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class UserDTO {

    @NotNull(message = "Имя пользователя не должно быть пустым")
    private String username;

    @NotNull(message = "Пароль не должен быть пустым")
    private String password;

    @NotNull(message = "Адрес электронной почты не должен быть пустым")
    @Email(message = "Адрес электронной почты должен быть действительным")
    private String email;
}
