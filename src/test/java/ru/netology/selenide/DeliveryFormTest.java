package ru.netology.selenide;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Selenide.$;

public class DeliveryFormTest {

    public String generateDate(int days, String pattern) {
        return LocalDate.now().plusDays(days).format(DateTimeFormatter.ofPattern(pattern));
    }

    // Позитивный сценарий с валидными данными - успешное
    // бронирование встречи на указанную дату
    @Test
    void shouldBookMeetingWithValidValues() {

        String planningDate = generateDate(4, "dd.MM.yyyy");

        Selenide.open("http://localhost:9999/");
        SelenideElement form = $("form");
        form.$("[data-test-id='city'] .input__control").setValue("Краснодар");
        form.$("[data-test-id='date'] .input__control").press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(planningDate);
        form.$("[data-test-id='name'] .input__control").setValue("Иванов Иван");
        form.$("[data-test-id='phone'] .input__control").setValue("+79111234567");
        form.$("[data-test-id='agreement']").click();
        form.$(".grid-row .button").click();
        $("[data-test-id='notification'] .notification__content")
                .should(Condition.visible, Duration.ofSeconds(15))
                .should(Condition.exactText("Встреча успешно забронирована на " + planningDate));
    }
}
