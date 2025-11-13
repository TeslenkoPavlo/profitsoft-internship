package ua.com.profitsoft.taskfirst.parser;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectMapper;
import ua.com.profitsoft.taskfirst.entity.Product;

import java.io.File;
import java.io.IOException;

/**
 * Парсер для JSON файлів з продуктами.
 * Використовує потоковий API (streaming) для уникнення завантаження
 * всього файлу в пам'ять, згідно з вимогою.
 */
public class ProductParser {

    private final ObjectMapper objectMapper;

    public ProductParser() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Створює ітератор, який потоково читає продукти з файлу.
     *
     * @param file Вхідний JSON-файл
     * @return MappingIterator, який дозволяє обходити продукти по одному
     * @throws IOException якщо виникає помилка читання файлу
     */
    public MappingIterator<Product> parseProducts(File file) throws IOException {

        // Налаштовуємо ObjectMapper на читання масиву об'єктів Product
        return objectMapper.readerFor(Product.class).readValues(file);

        /*
         * Примітка:
         * Метод readValues() ідеально підходить для завдання.
         * Він не завантажує всі дані одразу. Замість цього, він читає
         * файл по частинах, і можемо ітеруватися по об'єктах
         * (наприклад, через while(iterator.hasNext()))
         * і обробляти їх по одному.
         */
    }
}