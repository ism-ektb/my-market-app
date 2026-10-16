package ru.ism.mymarketapp.service;

import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.module.dto.out.CartFullOutDto;
import ru.ism.mymarketapp.module.dto.out.CartOutDto;

/** Предоставляет сведения о корзине текущего пользователя. */
public interface CartService {
    /**
     * Возвращает товары корзины и их общую стоимость.
     *
     * @return корзина с перечнем позиций и итоговой суммой
     */
    Mono<CartOutDto> getItemInCart();

    /**
     * Возвращает корзину, итоговую сумму и результаты проверки готовности к оплате.
     *
     * @return корзина с общей суммой, достаточностью средств и доступностью платёжного сервиса
     */
    Mono<CartFullOutDto> getItemInCartFull();
}
