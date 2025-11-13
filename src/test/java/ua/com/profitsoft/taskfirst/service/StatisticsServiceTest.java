package ua.com.profitsoft.taskfirst.service;

import java.net.URISyntaxException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.com.profitsoft.taskfirst.parser.ProductParser;

import java.io.File;
import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit-тести для StatisticsService.
 * Перевіряє коректність підрахунку статистики по різним атрибутам.
 */
class StatisticsServiceTest {

    private StatisticsService statisticsService;
    private File testJsonFile;

    @BeforeEach
    void setUp() throws URISyntaxException {
        // @BeforeEach запускається перед кожним @Test
        // Це гарантує, що кожен тест працює з "чистими" даними
        ProductParser parser = new ProductParser();
        statisticsService = new StatisticsService(parser);

        // Знаходимо наш тестовий файл у "test/resources"
        URL resource = getClass().getClassLoader().getResource("test_data.json");
        assertNotNull(resource, "Test JSON file not found!");
        testJsonFile = new File(resource.toURI());
    }

    @Test
    void testCalculateStatisticsByCategory() {
        // Очікуваний результат для "category"

        Map<String, Long> stats = statisticsService.calculateStatistics(
                List.of(testJsonFile), "category", 1);

        assertNotNull(stats);
        assertEquals(3, stats.size()); // Має бути 3 унікальні категорії
        assertEquals(3L, stats.get("Electronics"));
        assertEquals(1L, stats.get("Kitchen"));
        assertEquals(1L, stats.get("Furniture"));
    }

    @Test
    void testCalculateStatisticsByTags() {
        // Очікуваний результат для "tags" (кожен тег рахується окремо)
        // tech: 3, office: 2, work: 1, home: 2, gift: 1, mobile: 1, audio: 1

        Map<String, Long> stats = statisticsService.calculateStatistics(
                List.of(testJsonFile), "tags", 1);

        assertNotNull(stats);
        assertEquals(7, stats.size()); // 7 унікальних тегів
        assertEquals(3L, stats.get("tech"));
        assertEquals(2L, stats.get("office"));
        assertEquals(2L, stats.get("home"));
        assertEquals(1L, stats.get("work"));
        assertEquals(1L, stats.get("gift"));
        assertEquals(1L, stats.get("mobile"));
        assertEquals(1L, stats.get("audio"));
    }

    @Test
    void testCalculateStatisticsByReleaseYear() {
        // Очікуваний результат для "releaseYear"
        // 2023: 3
        // 2022: 2

        Map<String, Long> stats = statisticsService.calculateStatistics(
                List.of(testJsonFile), "releaseYear", 1);

        assertNotNull(stats);
        assertEquals(2, stats.size()); // 2 унікальні роки
        assertEquals(3L, stats.get("2023"));
        assertEquals(2L, stats.get("2022"));
    }

    @Test
    void testCalculateStatisticsWithEmptyFile() {
        // Перевірка, що сервіс не падає на порожньому файлі (або файлі без [ ])
        // (парсер очікує масив, тому краще дати йому порожній список файлів)

        Map<String, Long> stats = statisticsService.calculateStatistics(
                Collections.emptyList(), "category", 1);

        assertNotNull(stats);
        assertTrue(stats.isEmpty(), "Statistics map should be empty for no files");
    }
}