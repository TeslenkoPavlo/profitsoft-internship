package ua.com.profitsoft.taskfirst.writer;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * Допоміжний клас для JAXB. Представляє один елемент <item>.
 */
@XmlAccessorType(XmlAccessType.FIELD) // Вказуємо JAXB, що брати поля
@XmlRootElement(name = "item") // Назва тегу <item>
public class StatisticsItem {

    @XmlElement(name = "value") // Назва тегу <value>
    private String value;

    @XmlElement(name = "count") // Назва тегу <count>
    private Long count;

    // Конструктор за замовчуванням (обов'язковий для JAXB)
    public StatisticsItem() {
    }

    public StatisticsItem(String value, Long count) {
        this.value = value;
        this.count = count;
    }

    // Getters (Setters не потрібні для запису)
    public String getValue() {
        return value;
    }

    public Long getCount() {
        return count;
    }
}