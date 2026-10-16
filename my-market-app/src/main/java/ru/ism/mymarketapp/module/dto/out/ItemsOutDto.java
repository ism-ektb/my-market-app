package ru.ism.mymarketapp.module.dto.out;

import java.util.List;

/**
 * Результат выдачи товаров, сгруппированных для отображения, с параметрами пагинации.
 *
 * @param items группы товаров
 * @param paging сведения о текущей странице и наличии соседних страниц
 */
public record ItemsOutDto(List<List<ItemOutDto>> items,
                          Paging paging) {
}
