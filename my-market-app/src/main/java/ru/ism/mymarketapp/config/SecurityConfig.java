package ru.ism.mymarketapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UserDetailsRepositoryReactiveAuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationFailureHandler;
import org.springframework.security.web.server.authentication.ServerAuthenticationFailureHandler;
import org.springframework.security.web.server.authentication.logout.RedirectServerLogoutSuccessHandler;
import org.springframework.security.web.server.authentication.logout.ServerLogoutSuccessHandler;
import org.springframework.security.web.server.csrf.*;
import ru.ism.mymarketapp.repository.UserRepository;
import ru.ism.mymarketapp.service.impl.UserServiceImpl;

import java.net.URI;

@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class SecurityConfig {

    @Bean
    public ReactiveUserDetailsService userDetailsService(UserRepository userRepository) {
        return new UserServiceImpl(userRepository);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ReactiveAuthenticationManager authenticationManager(ReactiveUserDetailsService userDetailsService) {
        return new UserDetailsRepositoryReactiveAuthenticationManager(userDetailsService);
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         ReactiveAuthenticationManager authenticationManager) {


               XorServerCsrfTokenRequestAttributeHandler xorHandler = new XorServerCsrfTokenRequestAttributeHandler();
        xorHandler.setTokenFromMultipartDataEnabled(true);

        return http
                 .csrf(csrf -> csrf
                        .csrfTokenRepository(new CookieServerCsrfTokenRepository())
                        .csrfTokenRequestHandler(xorHandler))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/registration", "/login").permitAll()
                        .pathMatchers("/items/**", "", "/", "/logout/**").permitAll()
                        .pathMatchers("/image/**").permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/form").hasRole("ADMIN")
                        .pathMatchers("/orders/**").hasRole("USER")
                        .anyExchange().hasRole("USER"))
                .formLogin(formLogin -> formLogin.loginPage("/login")
                        .authenticationFailureHandler(new RedirectServerAuthenticationFailureHandler("/login?error=")))
                .anonymous(Customizer.withDefaults())
                .logout(l -> l.logoutSuccessHandler(new RedirectServerLogoutSuccessHandler() {{
                    setLogoutSuccessUrl(URI.create("/login?logout="));
                }}))
                .build();
    }
}
