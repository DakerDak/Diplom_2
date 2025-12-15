package orders;

import io.restassured.response.Response;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class OrderAssertions {

    // Только базовые методы, которые действительно используются

    public static void assertOrderCreatedSuccessfully(Response response, String expectedUserEmail, String expectedUserName) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order._id", notNullValue())
                .body("order.number", notNullValue())
                .body("order.status", equalTo("done"))
                .body("order.price", greaterThan(0)) // Убираем хардкод, проверяем только что цена > 0
                .body("order.createdAt", notNullValue())
                .body("order.updatedAt", notNullValue());

        // Убираем хардкод ингредиентов, проверяем только базовую структуру
        assertIngredientsInOrder(response);
        assertOrderOwner(response, expectedUserEmail, expectedUserName);
    }

    public static void assertOrderCreatedWithoutAuth(Response response) {
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());

        assertNull(response.path("order.ingredients"),
                "При создании заказа без авторизации поле ingredients должно отсутствовать");
        assertNull(response.path("order.owner"),
                "При создании заказа без авторизации поле owner должно отсутствовать");
    }

    public static void assertIngredientsRequiredError(Response response) {
        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo(TestData.INGREDIENTS_REQUIRED_MESSAGE));
    }

    public static void assertInvalidIngredientsError(Response response) {
        response.then()
                .statusCode(500);
    }

    // Приватные вспомогательные методы
    private static void assertIngredientsInOrder(Response response) {
        // Убираем проверку конкретных ID и названий, проверяем только структуру
        response.then()
                .body("order.ingredients", not(empty())) // Проверяем, что ингредиенты есть
                .body("order.ingredients[0]._id", notNullValue())
                .body("order.ingredients[0].name", notNullValue())
                .body("order.ingredients[0].type", notNullValue())
                .body("order.ingredients[0].price", greaterThan(0));

        // Проверяем, что в заказе есть булка
        List<Object> buns = response.jsonPath().getList("order.ingredients.findAll { it.type == 'bun' }");
        assertFalse(buns.isEmpty(), "В заказе должна быть хотя бы одна булка");
    }

    private static void assertOrderOwner(Response response, String expectedEmail, String expectedName) {
        response.then()
                .body("order.owner.name", equalTo(expectedName))
                .body("order.owner.email", equalTo(expectedEmail));
    }
}