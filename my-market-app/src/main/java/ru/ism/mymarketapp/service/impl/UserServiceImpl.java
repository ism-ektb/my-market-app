package ru.ism.mymarketapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.repository.UserRepository;
import ru.ism.mymarketapp.service.UserService;

/** Ищет учётные записи в хранилище для аутентификации. */
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    /**
     * {@inheritDoc}
     */
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByEmail(username);
    }


}
