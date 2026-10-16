package ru.ism.mymarketapp.module.dto.out;

import java.util.List;

/**
 * Полное представление корзины с итоговой суммой и результатами проверки возможности оплаты.
 *
 * @param items позиции корзины
 * @param sum общая стоимость корзины
 * @param enoughMoneyToBuy достаточно ли средств для покупки
 * @param payServiceIsAvailable доступен ли платёжный сервис
 */
public record CartFullOutDto(
        List<ItemOutDto> items,
        long sum,
        boolean enoughMoneyToBuy,
        boolean payServiceIsAvailable
) {
}
