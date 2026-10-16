package ru.ism.mymarketapp.module.dto.out;

/**
 * Сведения о текущей странице результатов и доступности соседних страниц.
 *
 * @param pageSize количество элементов на странице
 * @param pageNumber номер текущей страницы, начиная с нуля
 * @param hasPrevious существует ли предыдущая страница
 * @param hasNext существует ли следующая страница
 */
public record Paging(int pageSize,
                     int pageNumber,
                     boolean hasPrevious,
                     boolean hasNext) {
}
