package ru.yandex.practicum.tests;

import io.qameta.allure.Description;
import org.apache.commons.lang3.RandomStringUtils;
import org.example.model.Courier;
import org.example.ru.yandex.practicum.steps.CourierSteps;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CourierLoginTest extends BaseTest {

    private final CourierSteps courierSteps = new CourierSteps();
    private Courier courier;

    @Before
    public void setUp() {
        courier = new Courier()
                .setLogin(RandomStringUtils.randomAlphabetic(15))
                .setPassword(RandomStringUtils.randomAlphabetic(15));
    }

    @Test
    @Description("Курьер может авторизоваться, успешный запрос возвращает правильный код ответа и id")
    public void shouldLoginCourierTest() {
        courierSteps.createCourier(courier)
                .statusCode(201)
                .body("ok", equalTo(true));

        courierSteps.loginCourier(courier)
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @Description("Ошибка при авторизации с неправильным логином или паролем")
    public void shouldReturnErrorWithWrongCredentialsTest() {
        courierSteps.createCourier(courier).statusCode(201);

        Courier wrongLogin = new Courier()
                .setLogin("wrong" + RandomStringUtils.randomAlphabetic(15))
                .setPassword(courier.getPassword());
        courierSteps.loginCourier(wrongLogin)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));

        Courier wrongPassword = new Courier()
                .setLogin(courier.getLogin())
                .setPassword("wrong" + RandomStringUtils.randomAlphabetic(15));
        courierSteps.loginCourier(wrongPassword)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Ошибка при авторизации, если не передан логин или пароль")
    public void shouldReturnErrorWhenFieldMissingTest() {
        courierSteps.createCourier(courier).statusCode(201);

        Courier withoutLogin = new Courier().setPassword(courier.getPassword());
        courierSteps.loginCourier(withoutLogin)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));

        Courier withoutPassword = new Courier().setLogin(courier.getLogin());
        courierSteps.loginCourier(withoutPassword)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Ошибка при авторизации несуществующего курьера")
    public void shouldReturnErrorWhenCourierDoesNotExistTest() {
        Courier nonExistentCourier = new Courier()
                .setLogin("nonexistent" + RandomStringUtils.randomAlphabetic(15))
                .setPassword(RandomStringUtils.randomAlphabetic(15));

        courierSteps.loginCourier(nonExistentCourier)
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @After
    public void tearDown() {
        Integer id = courierSteps.loginCourier(courier)
                .extract()
                .path("id");

        if (id != null) {
            courier.setId(id);
            courierSteps.deleteCourier(courier);
        }
    }
}



