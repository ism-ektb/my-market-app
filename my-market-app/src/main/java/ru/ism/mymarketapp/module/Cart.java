package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Корзина пользователя, хранящаяся в таблице {@code my_shop.carts}.
 */
@Data
@Table(name = "carts", schema = "my_shop")
@NoArgsConstructor
public class Cart {
    @Id
    private long cart_id;
    /** Название или связанный с корзиной пользовательский идентификатор. */
    private String name;

}
