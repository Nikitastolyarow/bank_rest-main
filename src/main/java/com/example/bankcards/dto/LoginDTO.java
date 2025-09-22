package com.example.bankcards.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginDTO {

    @NotNull(message = "Имя пользователя не должно быть пустым")
    private String username;

    @NotNull(message = "Пароль не должен быть пустым")
    private String password;
}
