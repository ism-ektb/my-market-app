package ru.ism.mymarketapp.module.dto.out;

import java.util.List;

/**
 * Представление заказа с позициями и итоговой стоимостью.
 *
 * @param id идентификатор заказа
 * @param items товары, включённые в заказ
 * @param totalSum общая стоимость заказа
 */
public record OrderOutDto(long id,
                          List<ItemShortOutDto> items,
                          long totalSum) {
}
