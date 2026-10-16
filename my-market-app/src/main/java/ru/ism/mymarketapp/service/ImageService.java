package ru.ism.mymarketapp.service;

import org.springframework.http.codec.multipart.FilePart;
import ru.ism.mymarketapp.module.Image;
import reactor.core.publisher.Mono;

/** Операции сохранения и получения изображений товаров. */
public interface ImageService {

    /**
     * Сохраняет загруженное изображение для товара.
     *
     * @param item_id идентификатор товара
     * @param filePart загружаемая часть файла
     * @return сигнал завершения сохранения
     */
    Mono<Void> savePhoto(long item_id, FilePart filePart);

    /**
     * Возвращает изображение товара или изображение-заглушку, если оно отсутствует.
     *
     * @param item_id идентификатор товара
     * @return изображение товара
     */
    Mono<Image> getPhoto(Long item_id);
}
