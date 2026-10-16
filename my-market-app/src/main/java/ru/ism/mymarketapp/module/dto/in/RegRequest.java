package ru.ism.mymarketapp.module.dto.in;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Данные, необходимые для регистрации пользователя.
 */
@Data
@NoArgsConstructor
public class RegRequest {
    private String email;
    private String password;

    /**
     * Создаёт запрос на регистрацию.
     *
     * @param email адрес электронной почты пользователя
     * @param password пароль пользователя в открытом виде; кодирование выполняется сервисом регистрации
     */
    public RegRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}
