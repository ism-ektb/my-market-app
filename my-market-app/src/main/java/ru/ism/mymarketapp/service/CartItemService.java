package ru.ism.mymarketapp.service;

import ru.ism.mymarketapp.module.enums.Action;
import reactor.core.publisher.Mono;

/** Операции изменения позиций и их количества в корзине текущего пользователя. */
public interface CartItemService {
    /**
     * Изменяет количество товара в корзине согласно указанному действию.
     *
     * @param itemId идентификатор товара
     * @param action действие над позицией: увеличение, уменьшение или удаление
     * @return сигнал завершения операции без значения
     */
    Mono<Void> changeItemInCart(long itemId, Action action);
}
