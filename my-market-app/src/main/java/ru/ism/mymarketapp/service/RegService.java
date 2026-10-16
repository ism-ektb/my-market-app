package ru.ism.mymarketapp.service;

import org.springframework.security.core.Authentication;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.module.User;
import ru.ism.mymarketapp.module.dto.in.RegRequest;

/** Создаёт учётные записи пользователей. */
public interface RegService {
    /**
     * Регистрирует пользователя по переданным данным.
     *
     * @param regRequest запрос с адресом электронной почты и паролем
     * @return сохранённая учётная запись
     */
    Mono<User> save (RegRequest regRequest);
}
