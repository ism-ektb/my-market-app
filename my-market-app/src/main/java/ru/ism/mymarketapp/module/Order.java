package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Заказ пользователя, сохраняемый в таблице {@code my_shop.orders}.
 */
@Table(schema = "my_shop", name = "orders")
@NoArgsConstructor
@Data
public class Order {
    @Id
    private long order_id;
    @Column(value = "user_id")
    private long userId;

    /**
     * Создаёт заказ для указанного пользователя.
     *
     * @param userId идентификатор владельца заказа
     */
    public Order(long userId) {
        this.userId = userId;
    }
}
