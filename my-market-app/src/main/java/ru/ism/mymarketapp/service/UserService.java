package ru.ism.mymarketapp.service;

import org.springframework.security.core.userdetails.ReactiveUserDetailsService;

/**
 * Реактивный сервис поиска пользователей для Spring Security.
 */
public interface UserService extends ReactiveUserDetailsService {
}
