package ua.com.profitsoft.taskfirst.writer;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

/**
 * Допоміжний клас для JAXB. Представляє кореневий елемент <statistics>.
 */
@XmlRootElement(name = "statistics") // Кореневий тег <statistics>
public class StatisticsWrapper {

    @XmlElement(name = "item") // Назва тегів для елементів списку
    private List<StatisticsItem> items;

    // Конструктор за замовчуванням (обов'язковий для JAXB)
    public StatisticsWrapper() {
    }

    public StatisticsWrapper(List<StatisticsItem> items) {
        this.items = items;
    }

    // Getter
    public List<StatisticsItem> getItems() {
        return items;
    }
}