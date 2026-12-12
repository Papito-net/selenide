package ru.netology.selenide;

import com.codeborne.selenide.*;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class DeliveryFormTest {

    public String generateDate(int days, String pattern) {
        return LocalDate.now().plusDays(days).format(DateTimeFormatter.ofPattern(pattern));
    }

    // Задача 1: тестирование формы заказа доставки карты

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


    // Задача 2: тестирование формы с автодополнением и календарём

    // Позитивный сценарий с валидными данными - выбор города
    // в форме автодополнения

    @Test
    void shouldAutocompleteCityOnValidInput() {

        String planningDate = generateDate(4, "dd.MM.yyyy");

        Selenide.open("http://localhost:9999/");
        SelenideElement form = $("form");

        // Создаём переменную, находим поле ввода "Город", берём первые два символа - "Кр", находим каждый пункт меню,
        // ждём до 4 сек пока список не станет больше нуля, выбираем пункт из списка который содержит текст из переменной,
        // кликаем по найденному пункту для подстановки его в поле
        String city = "Краснодар";
        form.$("[data-test-id='city'] .input__control").setValue(city.substring(0, 2));
        $$(".popup .menu .menu-item__control")
                .shouldHave(CollectionCondition.sizeGreaterThan(0))
                .findBy(Condition.text(city))
                .click();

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


    // Позитивный сценарий с валидными данными - выбор даты на неделю вперёд,
    // начиная от текущей даты

    @Test
    void shouldSelectDateOneWeekAheadInCalendar() {

        String planningDate = generateDate(7, "dd.MM.yyyy");
        String planningDay = generateDate(7, "d");
        String planningMonth = generateDate(7, "M");
        String defaultMonth = generateDate(3, "M");

        Selenide.open("http://localhost:9999/");
        SelenideElement form = $("form");

        // Создаём переменную, находим поле ввода "Город", берём первые два символа - "Кр", находим каждый пункт меню,
        // ждём до 4 сек пока список не станет больше нуля, выбираем пункт из списка который содержит текст из переменной,
        // кликаем по найденному пункту для подстановки его в поле
        String city = "Краснодар";
        form.$("[data-test-id='city'] .input__control").setValue(city.substring(0, 2));
        $$(".popup .menu .menu-item__control")
                .shouldHave(CollectionCondition.sizeGreaterThan(0))
                .findBy(Condition.text(city))
                .click();

        // Очищаем поле ввода даты и кликаем для вызова календаря
        form.$("[data-test-id='date'] .input__control").press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(planningDate);
        form.$("[data-test-id='date'] .input__control").click();
        // Сравниваем месяцы: если дата (+7 дней) перешла на следующий месяц - сдвигаемся на один месяц вперёд
        if (!planningMonth.equals(defaultMonth)) {
            $(".calendar__arrow_direction_right[data-step='1']").click();
        }
        // Кликаем по необходимой дате в календаре
        $$(".calendar__day")
                .findBy(Condition.exactText(planningDay))
                .click();

        form.$("[data-test-id='name'] .input__control").setValue("Иванов Иван");
        form.$("[data-test-id='phone'] .input__control").setValue("+79111234567");
        form.$("[data-test-id='agreement']").click();
        form.$(".grid-row .button").click();
        $("[data-test-id='notification'] .notification__content")
                .should(Condition.visible, Duration.ofSeconds(15))
                .should(Condition.exactText("Встреча успешно забронирована на " + planningDate));
    }
}
