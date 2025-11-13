package ua.com.profitsoft.taskfirst.service;

import ua.com.profitsoft.taskfirst.entity.Category;
import ua.com.profitsoft.taskfirst.entity.Product;
import ua.com.profitsoft.taskfirst.parser.ProductParser;
import com.fasterxml.jackson.databind.MappingIterator;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Сервіс для підрахунку статистики по продуктах.
 * Використовує пул потоків для паралельної обробки файлів.
 */
public class StatisticsService {

    private final ProductParser productParser;

    public StatisticsService(ProductParser productParser) {
        this.productParser = productParser;
    }

    /**
     * Розраховує статистику з кількох файлів паралельно.
     *
     * @param files     Список JSON файлів для обробки.
     * @param attribute Атрибут, по якому ведеться підрахунок ("category", "tags", "releaseYear").
     * @param numThreads Кількість потоків у пулі.
     * @return Map, де ключ - це значення атрибута, а значення - кількість входжень.
     */
    public Map<String, Long> calculateStatistics(List<File> files, String attribute, int numThreads) {
        // Використовуємо ConcurrentHashMap для потоко-безпечного збору статистики
        Map<String, Long> statisticsMap = new ConcurrentHashMap<>();

        // Створюємо пул потоків з фіксованою кількістю
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        for (File file : files) {
            // Для кожного файлу створюємо нове завдання
            executor.submit(() -> {
                try {
                    // Використовуємо наш парсер, який читає файл потоково
                    MappingIterator<Product> iterator = productParser.parseProducts(file);

                    while (iterator.hasNext()) {
                        Product product = iterator.next();
                        processProduct(product, attribute, statisticsMap);
                    }
                } catch (IOException e) {
                    // Обробка помилок для конкретного файлу
                    System.err.println("Error processing file " + file.getName() + ": " + e.getMessage());
                }
            });
        }

        // Завершуємо прийом нових завдань
        executor.shutdown();
        try {
            // Чекаємо завершення всіх завдань у пулі
            if (!executor.awaitTermination(60, TimeUnit.MINUTES)) {
                executor.shutdownNow(); // Примусово завершуємо, якщо час вийшов
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        return statisticsMap;
    }

    /**
     * Обробляє один продукт і оновлює мапу статистики.
     */
    private void processProduct(Product product, String attribute, Map<String, Long> statisticsMap) {
        // Отримуємо список значень для атрибута
        List<String> values = extractAttributeValues(product, attribute);

        for (String value : values) {
            // Потоко-безпечно оновлюємо лічильник
            // merge() - атомарна операція, ідеально для ConcurrentHashMap
            statisticsMap.merge(value, 1L, Long::sum);
        }
    }

    /**
     * Допоміжний метод для отримання значень атрибута.
     * Обробляє "tags" як особливий випадок.
     */
    private List<String> extractAttributeValues(Product product, String attribute) {
        if (product == null) {
            return List.of(); // Повертаємо порожній список, якщо продукт null
        }

        return switch (attribute.toLowerCase()) {
            case "category" -> {
                // Перевірка на null перед викликом getName()
                Category category = product.getCategory();
                yield (category != null && category.getName() != null) ?
                        List.of(category.getName()) : List.of("UNKNOWN");
            }
            case "releaseyear" -> List.of(String.valueOf(product.getReleaseYear()));

            case "tags" -> {
                // Обробка атрибута з кількома значеннями
                String tags = product.getTags();
                if (tags == null || tags.isEmpty()) {
                    yield List.of("NO_TAGS");
                } else {
                    // Розбиваємо рядок по комі та прибираємо зайві пробіли
                    yield Arrays.stream(tags.split(","))
                            .map(String::trim)
                            .filter(tag -> !tag.isEmpty())
                            .toList();
                }
            }
            // Додайте 'default' для обробки невідомих атрибутів
            default -> {
                System.err.println("Warning: Unknown attribute '" + attribute + "'");
                yield List.of(); // Повертаємо порожній список для невідомих атрибутів
            }
        };
    }
}