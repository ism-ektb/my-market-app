package ru.ism.mymarketapp.module.dto.out;

/**
 * Подробное представление товара, включая его изображение и количество в корзине.
 *
 * @param id идентификатор товара
 * @param title название товара
 * @param description описание товара
 * @param imgPath путь к изображению товара
 * @param price цена одной единицы товара
 * @param count количество товара в корзине
 */
public record ItemOutDto(long id,
                         String title,
                         String description,
                         String imgPath,
                         long price,
                         int count) {
}
