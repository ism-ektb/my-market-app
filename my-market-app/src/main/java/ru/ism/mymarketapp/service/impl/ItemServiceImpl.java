package ru.ism.mymarketapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import ru.ism.mymarketapp.mapper.ItemMapper;
import ru.ism.mymarketapp.module.CartItemWithQuantity;
import ru.ism.mymarketapp.module.Item;
import ru.ism.mymarketapp.module.ItemWithQuantity;
import ru.ism.mymarketapp.module.User;
import ru.ism.mymarketapp.module.dto.in.ItemInDto;
import ru.ism.mymarketapp.module.dto.out.ItemOutDto;
import ru.ism.mymarketapp.module.dto.out.Paging;
import ru.ism.mymarketapp.module.enums.Sorting;
import ru.ism.mymarketapp.repository.CartItemWithQuantityRepo;
import ru.ism.mymarketapp.repository.ItemRepository;
import ru.ism.mymarketapp.repository.ItemWithQuantityRepo;
import ru.ism.mymarketapp.service.ItemService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Реализация операций каталога, включая поиск, сортировку и пагинацию. */
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final CartItemWithQuantityRepo cartItemWithQuantityRepo;
    private final ItemWithQuantityRepo itemWithQuantityRepo;

    /**
     * {@inheritDoc}
     *
     * @param id идентификатор товара
     * @return товар с количеством в корзине
     */
    @Override
    public Mono<ItemOutDto> getItem(long id) {
        return itemRepository.findById(id)
                .flatMap(item -> getUserId()
                        .flatMap(userId -> cartItemWithQuantityRepo.findByCartId(userId)
                                .filter(ciwq -> ciwq.getItemId() == id)
                                .next()
                                .map(CartItemWithQuantity::getItem_with_quantity_id)
                                .flatMap(itemWithQuantityRepo::findById)
                                .switchIfEmpty(Mono.just(new ItemWithQuantity(0, id, 0)))
                                .map(iwq -> itemMapper.toItemMapperDto(iwq, item))));
    }

    /**
     * Ищет товары по строке, сортировке и параметрам пагинации, затем формирует
     * группы по три элемента для отображения; неполная последняя группа дополняется заглушками.
     *
     * @param query параметры поиска, сортировки и пагинации
     * @return сгруппированный список найденных товаров
     */

    public Mono<List<List<ItemOutDto>>> searchItems(Map<String, String> query) {
        String search = query.getOrDefault("search", "") + "%";
        Sort sort = switch (Sorting.valueOf(query.getOrDefault("sort", "NO"))) {
            case ALPHA -> Sort.by("title");
            case PRICE -> Sort.by("price");
            case NO -> Sort.by("id");
        };
        Comparator<ItemOutDto> comparator = switch (Sorting.valueOf(query.getOrDefault("sort", "NO"))) {
            case ALPHA -> Comparator.comparing(ItemOutDto::title);
            case PRICE -> Comparator.comparing(ItemOutDto::price);
            case NO -> Comparator.comparing(ItemOutDto::id);
        };
        int pageNumber = Integer.parseInt(query.getOrDefault("pageNumber", "0"));
        int pageSize = Integer.parseInt(query.getOrDefault("pageSize", "10"));
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        return itemRepository.findAllByTitleLikeIgnoreCase(search, pageable)
                .flatMap(item -> getUserId()
                        .flatMap(userId -> cartItemWithQuantityRepo.findByCartId(userId)
                                .filter(ciwq -> ciwq.getItemId() == item.getId())
                                .next()
                                .map(CartItemWithQuantity::getItem_with_quantity_id)
                                .flatMap(itemWithQuantityRepo::findById)
                                .switchIfEmpty(Mono.just(new ItemWithQuantity(0, item.getId(), 0)))
                                .map(iwq -> itemMapper.toItemMapperDto(iwq, item))))
                .collectList()
                .map(list -> {
                    list.sort(comparator);
                    List<List<ItemOutDto>> list3 = new ArrayList<>(IntStream.range(0, list.size())
                            .boxed()
                            .collect(Collectors.groupingBy(e -> e / 3, Collectors.mapping(list::get, Collectors.toList()))).values());
                    var noItem = new ItemOutDto(-1L, "", "", "", 0, 0);
                    List<ItemOutDto> lastList = list3.get(list3.size() - 1);
                    switch (lastList.size()) {
                        case 2:
                            lastList.add(noItem);
                            break;
                        case 1:
                            lastList.add(noItem);
                            lastList.add(noItem);
                    }
                    return list3;
                });
    }

    /**
     * {@inheritDoc}
     *
     * @param itemInDto данные создаваемого товара
     * @return идентификатор сохранённого товара
     * @throws IOException если обработка данных товара завершилась ошибкой ввода-вывода
     */
    @Override
    @Transactional
    public Mono<Long> createItem(ItemInDto itemInDto) throws IOException {
        return itemRepository.save(itemMapper.toItem(itemInDto)).map(Item::getId);
    }

    /**
     * {@inheritDoc}
     *
     * @param query параметры поиска, сортировки и пагинации
     * @return сведения о текущей странице
     */
    @Override
    public Mono<Paging> getPage(Map<String, String> query) {
        String search = query.getOrDefault("search", "") + "%";
        Sort sort = switch (Sorting.valueOf(query.getOrDefault("sort", "NO"))) {
            case ALPHA -> Sort.by("title");
            case PRICE -> Sort.by("price");
            case NO -> Sort.by("id");
        };
        int pageNumber = Integer.parseInt(query.getOrDefault("pageNumber", "0"));
        int pageSize = Integer.parseInt(query.getOrDefault("pageSize", "10"));
        Pageable pageable = PageRequest.of((pageNumber + 1) * pageSize, 1, sort);

        return itemRepository.findAllByTitleLikeIgnoreCase(search, pageable)
                .hasElements()
                .map(next -> new Paging(pageSize, pageNumber, pageNumber > 0, next));
    }

    private Mono<Long> getUserId() {
        User defaultUser = new User();
        defaultUser.setId(-1);
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .map(authentication ->
                        authentication.getName().equals("anonymousUser") ? defaultUser : authentication.getPrincipal())
                .map(object -> (User) object)
                .map(User::getId);
    }
}
