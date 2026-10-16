package ru.ism.mymarketapp.service;

import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.module.dto.in.ItemInDto;
import ru.ism.mymarketapp.module.dto.out.ItemOutDto;
import ru.ism.mymarketapp.module.dto.out.Paging;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Операции поиска, получения и создания товаров каталога. */
public interface ItemService {

    /**
     * Возвращает товар по идентификатору с количеством в корзине текущего пользователя.
     *
     * @param id идентификатор товара
     * @return товар или пустой результат, если товар не найден
     */
    Mono<ItemOutDto> getItem(long id);

    /**
     * Ищет товары по параметрам запроса с сортировкой и пагинацией.
     * Для отображения результаты группируются по три; недостающие позиции последней
     * группы заполняются заглушками с идентификатором {@code -1}.
     *
     * @param query параметры поиска, сортировки и пагинации
     * @return найденные товары, разбитые на группы для отображения
     */
    Mono<List<List<ItemOutDto>>> searchItems(Map<String, String> query);

    /**
     * Вычисляет сведения о текущей странице и наличии соседних страниц.
     *
     * @param query параметры поиска, сортировки и пагинации
     * @return сведения о пагинации
     */
    Mono<Paging> getPage(Map<String, String> query);

    /**
     * Сохраняет новый товар каталога.
     *
     * @param itemInDto данные создаваемого товара
     * @return идентификатор сохранённого товара
     * @throws IOException если при обработке данных товара произошла ошибка ввода-вывода
     */
    Mono<Long> createItem(ItemInDto itemInDto) throws IOException;
}
