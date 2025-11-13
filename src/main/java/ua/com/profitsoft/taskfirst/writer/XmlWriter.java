package ua.com.profitsoft.taskfirst.writer;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Клас для запису статистики у XML-файл.
 */
public class XmlWriter {

    /**
     * Зберігає відсортовану статистику у XML-файл.
     *
     * @param statisticsMap  Мапа зі статистикою (не відсортована).
     * @param outputFilePath Шлях до вихідного файлу.
     * @throws JAXBException якщо виникає помилка при генерації XML.
     */
    public void writeStatisticsToXml(Map<String, Long> statisticsMap, String outputFilePath) throws JAXBException {

        // 1. Сортування
        List<StatisticsItem> sortedItems = statisticsMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .map(entry -> new StatisticsItem(entry.getKey(), entry.getValue()))
                .toList();

        // 2. Створення обгортки для JAXB
        StatisticsWrapper wrapper = new StatisticsWrapper(sortedItems);

        // 3. Налаштування JAXB Marshaller (конвертер Java -> XML)
        JAXBContext context = JAXBContext.newInstance(StatisticsWrapper.class);
        Marshaller marshaller = context.createMarshaller();

        // Вмикаємо форматування (відступи, переноси рядків) для читабельності
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

        // 4. Запис у файл
        File outputFile = new File(outputFilePath);
        marshaller.marshal(wrapper, outputFile);
    }
}