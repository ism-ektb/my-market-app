package ru.ism.mymarketapp.service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.module.dto.out.OrderOutDto;

/** Операции получения заказов и оформления покупки текущим пользователем. */
public interface OrderService {
    /**
     * Возвращает все заказы текущего пользователя с позициями и итоговыми суммами.
     *
     * @return поток заказов пользователя
     */
    Flux<OrderOutDto> getOrders();

    /**
     * Возвращает заказ по идентификатору.
     *
     * @param orderId идентификатор заказа
     * @return заказ с позициями и итоговой суммой
     */
    Mono<OrderOutDto> getOrder(long orderId);

    /**
     * Оформляет заказ по содержимому корзины и инициирует оплату.
     *
     * @return идентификатор созданного заказа
     */
    Mono<Long> buy();
}
