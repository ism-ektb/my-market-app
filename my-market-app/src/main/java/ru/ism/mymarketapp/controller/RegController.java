package ru.ism.mymarketapp.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.module.dto.in.RegRequest;
import ru.ism.mymarketapp.service.RegService;

import java.util.Map;

import static org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository.DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME;

/**
 * Контроллер регистрации нового пользователя.
 * Сразу после успешной регистрации проходит аутентификация.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class RegController {

    private final RegService regService;

    private final ReactiveAuthenticationManager authenticationManager;

    @GetMapping("/login")
    public Mono<String> showLoginPage(@RequestParam(value = "error", required = false) String error,
                                              @RequestParam(value = "logout", required = false) String logout, Model model) {
        model.addAttribute("loginError", error != null);
        model.addAttribute("loggedOut", logout != null);

        return Mono.empty().thenReturn("login");
    }

    @GetMapping("/registration")
    public Mono<String> showForm(Model model) {
        model.addAttribute("user", new RegRequest());
        return Mono.empty().thenReturn("registr");
    }

    @PostMapping("/registration")
    public Mono<String> processForm(@ModelAttribute RegRequest user, Model model, ServerWebExchange exchange) {

        return regService.save(user)
                .flatMap(user1 -> {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(user1, user.getPassword(), user1.getAuthorities());
                    return authenticationManager.authenticate(authToken);
                })
                .flatMap(authentication -> ReactiveSecurityContextHolder.getContext()
                        .doOnSuccess(securityContext ->
                                securityContext.setAuthentication(authentication)))
                .flatMap(securityContext -> exchange.getSession()
                        .doOnSuccess(session -> session.getAttributes()
                                .put(DEFAULT_SPRING_SECURITY_CONTEXT_ATTR_NAME, securityContext)))
                .thenReturn("redirect:/")
                .onErrorResume(DuplicateKeyException.class, error -> {
                    user.setPassword(null);
                    model.addAttribute("user", user);
                    model.addAttribute("registrationError", "Пользователь с таким email уже существует.");
                    return Mono.just("registr");
                })
                .onErrorResume(error -> {
                    log.error("Registration failed", error);
                    user.setPassword(null);
                    model.addAttribute("user", user);
                    model.addAttribute("registrationError",
                            "Не удалось зарегистрироваться. Попробуйте ещё раз позже.");
                    return Mono.just("registr");
                });
    }

    public record Param(boolean error, boolean logout) {
    }
}
