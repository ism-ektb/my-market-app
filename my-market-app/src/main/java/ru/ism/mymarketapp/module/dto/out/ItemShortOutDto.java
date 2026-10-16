package ru.ism.mymarketapp.module.dto.out;

/**
 * Краткое представление товара, используемое в сведениях о заказе.
 *
 * @param id идентификатор товара
 * @param title название товара
 * @param price цена одной единицы товара
 * @param count количество товара в заказе
 */
public record ItemShortOutDto(long id,
                              String title,
                              long price,
                              int count) {
}
