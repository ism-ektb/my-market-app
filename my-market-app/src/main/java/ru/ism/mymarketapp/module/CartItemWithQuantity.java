package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Связывает корзину с записью о товаре и его количестве.
 * Пара идентификаторов корзины и записи количества образует составной ключ;
 * идентификатор товара хранится для быстрого поиска по корзине.
 */
@Data
@NoArgsConstructor
@Table(schema = "my_shop", name = "carts_item_with_quantity")
public class CartItemWithQuantity {
    @Column(value = "cart_id")
    private long cartId;
    private long item_with_quantity_id;
    @Column(value = "item_id")
    private long itemId;

    /**
     * Создаёт связь между корзиной, записью количества и товаром.
     *
     * @param cartId идентификатор корзины
     * @param item_with_quantity_id идентификатор записи о количестве товара
     * @param itemId идентификатор товара
     */
    public CartItemWithQuantity(long cartId, long item_with_quantity_id, long itemId) {
        this.item_with_quantity_id = item_with_quantity_id;
        this.cartId = cartId;
        this.itemId = itemId;
    }
}
