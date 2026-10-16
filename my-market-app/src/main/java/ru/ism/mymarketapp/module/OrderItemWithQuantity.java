package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Связывает заказ с позицией товара и его количеством.
 * Идентификаторы заказа и позиции образуют составной ключ; идентификатор товара
 * хранится для быстрого получения списка товаров заказа.
 */
@Data
@Table(schema = "my_shop", name = "order_item_with_quantity")
@NoArgsConstructor
public class OrderItemWithQuantity {
    @Column(value = "order_id")
    private long orderId;
    private long item_with_quantity_id;
    @Column(value = "item_id")
    private long itemId;
}
