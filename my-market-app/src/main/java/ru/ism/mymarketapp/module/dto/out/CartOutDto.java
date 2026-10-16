package ru.ism.mymarketapp.module.dto.out;

import java.util.List;

/**
 * Представление корзины с перечнем товаров и общей стоимостью.
 *
 * @param items позиции корзины
 * @param sum общая стоимость корзины
 */
public record CartOutDto(
        List<ItemOutDto> items,
        long sum
) {
}
