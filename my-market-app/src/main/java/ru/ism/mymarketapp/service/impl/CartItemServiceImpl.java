package ru.ism.mymarketapp.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.module.CartItemWithQuantity;
import ru.ism.mymarketapp.module.ItemWithQuantity;
import ru.ism.mymarketapp.module.User;
import ru.ism.mymarketapp.module.enums.Action;
import ru.ism.mymarketapp.repository.CartItemWithQuantityRepo;
import ru.ism.mymarketapp.repository.ItemWithQuantityRepo;
import ru.ism.mymarketapp.service.CartItemService;

import java.util.Map;
import java.util.function.Function;

/**
 * Реализация операций добавления, изменения и удаления товаров в корзине
 * аутентифицированного пользователя.
 */
@Service
public class CartItemServiceImpl implements CartItemService {

    private final ItemWithQuantityRepo itemWithQuantityRepo;
    private final CartItemWithQuantityRepo cartItemWithQuantityRepo;
    private final Map<Action, Function<ItemWithQuantity, Mono<Void>>> actionHandlers;

    @Autowired
    public CartItemServiceImpl(ItemWithQuantityRepo itemWithQuantityRepo, CartItemWithQuantityRepo cartItemWithQuantityRepo) {
        this.itemWithQuantityRepo = itemWithQuantityRepo;
        this.cartItemWithQuantityRepo = cartItemWithQuantityRepo;
        this.actionHandlers = Map.of(
                Action.PLUS, this::handlePlus,
                Action.MINUS, this::handleMinus,
                Action.DELETE, this::handleDelete
        );
    }

    /**
     * Изменяет количество выбранного товара: при отсутствии позиции создаёт её,
     * затем выполняет действие и сохраняет либо удаляет позицию.
     *
     * @param itemId идентификатор товара
     * @param action действие над количеством товара
     * @return сигнал завершения операции
     */
    @Override
    @Transactional
    public Mono<Void> changeItemInCart(long itemId, Action action) {
        return getUserId()
                .flatMap(userId -> cartItemWithQuantityRepo.findByCartId(userId)
                        .filter(c -> c.getItemId() == itemId)
                        .next()
                        .switchIfEmpty(itemWithQuantityRepo.save(new ItemWithQuantity(itemId, 0))
                                .map(newIwq -> newIwq.getId())
                                .flatMap(iwqId -> cartItemWithQuantityRepo.save(new CartItemWithQuantity(userId, iwqId, itemId))))
                        .flatMap(ciwq -> itemWithQuantityRepo.findById(ciwq.getItem_with_quantity_id()))
                        .flatMap(iwq -> actionHandlers.get(action).apply(iwq)));
    }

    /**
     * Увеличивает количество товара на единицу и сохраняет позицию.
     *
     * @param iwq изменяемая позиция
     * @return сигнал завершения сохранения
     */
    private Mono<Void> handlePlus(ItemWithQuantity iwq) {
        iwq.setQuantity(iwq.getQuantity() + 1);
        return itemWithQuantityRepo.save(iwq).then();
    }

    /**
     * Уменьшает количество товара; позиция с количеством не более единицы удаляется.
     *
     * @param iwq изменяемая позиция
     * @return сигнал завершения сохранения или удаления
     */
    private Mono<Void> handleMinus(ItemWithQuantity iwq) {
        if (iwq.getQuantity() > 1) {
            iwq.setQuantity(iwq.getQuantity() - 1);
            return itemWithQuantityRepo.save(iwq).then();
        } else {
            return itemWithQuantityRepo.deleteById(iwq.getId());
        }
    }

    /**
     * Удаляет позицию товара из корзины.
     *
     * @param iwq удаляемая позиция
     * @return сигнал завершения удаления
     */
    private Mono<Void> handleDelete(ItemWithQuantity iwq) {
        return itemWithQuantityRepo.deleteById(iwq.getId());
    }

    private Mono<Long> getUserId() {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(Authentication::getPrincipal)
                .map(object -> (User) object)
                .map(User::getId);
    }
}
