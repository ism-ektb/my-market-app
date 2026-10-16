package ru.ism.mymarketapp.module;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Изображение товара, сохранённое в базе данных в виде массива байтов.
 */
@Data
@NoArgsConstructor
@Table(schema = "my_shop", name = "images")
public class Image {
    @Id
    private long image_id;
    @Column(value = "item_id")
    /** Идентификатор товара, к которому относится изображение. */
    private long itemId;
    /** Содержимое изображения. */
    private byte[] image;
}
