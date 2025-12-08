package orders;


import io.restassured.response.Response;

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
                .body("order.price", equalTo(TestData.TOTAL_PRICE))
                .body("order.createdAt", notNullValue())
                .body("order.updatedAt", notNullValue());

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
        response.then()
                .body("order.ingredients", hasSize(2))
                .body("order.ingredients[0]._id", equalTo(TestData.BUN_ID))
                .body("order.ingredients[0].name", equalTo(TestData.BUN_NAME))
                .body("order.ingredients[0].type", equalTo("bun"))
                .body("order.ingredients[0].price", equalTo(TestData.BUN_PRICE))
                .body("order.ingredients[1]._id", equalTo(TestData.MEAT_ID))
                .body("order.ingredients[1].name", equalTo(TestData.MEAT_NAME))
                .body("order.ingredients[1].type", equalTo("main"))
                .body("order.ingredients[1].price", equalTo(TestData.MEAT_PRICE));
    }

    private static void assertOrderOwner(Response response, String expectedEmail, String expectedName) {
        response.then()
                .body("order.owner.name", equalTo(expectedName))
                .body("order.owner.email", equalTo(expectedEmail));
    }
}