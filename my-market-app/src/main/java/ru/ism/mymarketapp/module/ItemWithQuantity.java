package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Позиция корзины или заказа: ссылка на товар и количество его единиц.
 */
@Data
@NoArgsConstructor
@Table(name = "item_with_quantity", schema = "my_shop")
public class ItemWithQuantity {
    @Id
    private long id;
    private long item_id;
    private int quantity;

    /**
     * Создаёт позицию с заданным идентификатором.
     *
     * @param id идентификатор позиции
     * @param item_id идентификатор товара
     * @param quantity количество товара
     */
    public ItemWithQuantity(long id, long item_id, int quantity) {
        this.id = id;
        this.item_id = item_id;
        this.quantity = quantity;
    }

    /**
     * Создаёт новую позицию без предварительно заданного идентификатора.
     *
     * @param item_id идентификатор товара
     * @param quantity количество товара
     */
    public ItemWithQuantity(long item_id, int quantity) {
        this.item_id = item_id;
        this.quantity = quantity;
    }
}
