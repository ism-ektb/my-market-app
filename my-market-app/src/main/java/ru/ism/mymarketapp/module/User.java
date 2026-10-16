package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Учётная запись пользователя и данные аутентификации для Spring Security.
 * Роль {@code ADMIN} преобразуется в полномочие {@code ROLE_ADMIN};
 * для остальных пользователей назначается {@code ROLE_USER}.
 */
@Table(name = "users", schema = "my_shop")
@NoArgsConstructor
@Data
public class User implements UserDetails {
   @Id
    private long id;
    private String email;
    private String password;
    private String roles;

    @Override
    /** Возвращает полномочия, соответствующие роли пользователя. */
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (roles != null && roles.equals("ADMIN")) {
            return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else {
            return List.of(new SimpleGrantedAuthority("ROLE_USER"));
        }
    }

    @Override
    /** {@inheritDoc} */
    public String getPassword() {
        return password;
    }

    @Override
    /** Использует адрес электронной почты в качестве имени пользователя. */
    public String getUsername() {
        return email;
    }

    @Override
    /** {@inheritDoc} */
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    /** {@inheritDoc} */
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    /** {@inheritDoc} */
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    /** {@inheritDoc} */
    public boolean isEnabled() {
        return true;
    }
}
