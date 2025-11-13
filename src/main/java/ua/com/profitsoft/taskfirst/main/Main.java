package ua.com.profitsoft.taskfirst.main;

import ua.com.profitsoft.taskfirst.parser.ProductParser;
import ua.com.profitsoft.taskfirst.service.StatisticsService;
import ua.com.profitsoft.taskfirst.writer.XmlWriter;

import javax.xml.bind.JAXBException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Головний клас програми, що запускає процес парсингу та генерації статистики.
 */
public class Main {

    // Кількість потоків для пулу (для експериментів)
    private static final int NUM_THREADS = 8; // Можете змінювати (1, 2, 4, 8)

    public static void main(String[] args) {

        // 1. Перевірка аргументів запуску
        if (args.length < 2) {
            System.out.println("Usage: java -jar app.jar <folder_path> <attribute_name>");
            System.out.println("Supported attributes: category, releaseYear, tags");
            return;
        }

        String folderPath = args[0];
        String attribute = args[1];

        // 2. Ініціалізація компонентів
        ProductParser parser = new ProductParser();
        StatisticsService service = new StatisticsService(parser);
        XmlWriter writer = new XmlWriter();

        try {
            // 3. Пошук JSON файлів у папці
            List<File> jsonFiles = findJsonFiles(folderPath);
            if (jsonFiles.isEmpty()) {
                System.out.println("No JSON files found in directory: " + folderPath);
                return;
            }

            System.out.println("Found " + jsonFiles.size() + " JSON files. Starting processing...");
            long startTime = System.currentTimeMillis();

            // 4. Запуск сервісу та підрахунок статистики
            Map<String, Long> statistics = service.calculateStatistics(jsonFiles, attribute, NUM_THREADS);

            long endTime = System.currentTimeMillis();
            System.out.println("Processing finished in " + (endTime - startTime) + " ms (using " + NUM_THREADS + " threads).");


            // 5. Формування імені вихідного файлу
            String outputFileName = "statistics_by_" + attribute.toLowerCase() + ".xml";

            // 6. Запис результату в XML
            writer.writeStatisticsToXml(statistics, outputFileName);

            System.out.println("Successfully created statistics file: " + outputFileName);

        } catch (IOException e) {
            System.err.println("Error reading files: " + e.getMessage());
        } catch (JAXBException e) {
            System.err.println("Error writing XML file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Знаходить усі файли з розширенням .json у вказаній папці.
     */
    private static List<File> findJsonFiles(String folderPath) throws IOException {
        Path path = Paths.get(folderPath);
        if (!Files.isDirectory(path)) {
            throw new IOException("Provided path is not a directory: " + folderPath);
        }

        try (var stream = Files.walk(path, 1)) { // '1' означає не заходити у підпапки
            return stream
                    .filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .filter(file -> file.getName().toLowerCase().endsWith(".json"))
                    .collect(Collectors.toList());
        }
    }
}