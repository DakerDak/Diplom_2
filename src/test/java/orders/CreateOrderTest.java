package orders;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import user.UserHelper;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("API тесты для Stellar Burgers")
@Feature("Создание заказа")
@DisplayName("Тесты на создание заказа")
public class СreatingOrderTest {

    private String createdUserToken;
    private final String BASE_URL = "https://stellarburgers.education-services.ru";

    @AfterEach
    public void tearDown() {
        if (createdUserToken != null) {
            UserHelper.deleteUser(createdUserToken);
        }
    }

    /**
     * Метод для создания заказа
     */
    @Step("Создать заказ")
    private Response createOrder(String token, String[] ingredients) {
        String ingredientsJson;
        if (ingredients != null && ingredients.length > 0) {
            // Формируем JSON с массивом ингредиентов
            StringBuilder jsonBuilder = new StringBuilder("{\"ingredients\": [");
            for (int i = 0; i < ingredients.length; i++) {
                jsonBuilder.append("\"").append(ingredients[i]).append("\"");
                if (i < ingredients.length - 1) {
                    jsonBuilder.append(",");
                }
            }
            jsonBuilder.append("]}");
            ingredientsJson = jsonBuilder.toString();
        } else {
            ingredientsJson = "{\"ingredients\": []}";
        }

        if (token != null && !token.isEmpty()) {
            return given()
                    .baseUri(BASE_URL)
                    .header("Authorization", token)
                    .contentType("application/json")
                    .body(ingredientsJson)
                    .when()
                    .post("/api/orders");
        } else {
            return given()
                    .baseUri(BASE_URL)
                    .contentType("application/json")
                    .body(ingredientsJson)
                    .when()
                    .post("/api/orders");
        }
    }

    /**
     * Тест 1: Создание заказа с авторизацией и ингредиентами
     */
    @Test
    @DisplayName("✅ Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredients() {
        // Создаем пользователя
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(email, "password123", name);
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Создаем заказ с ингредиентами
        String[] ingredients = {"61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f"};
        Response response = createOrder(createdUserToken, ingredients);

        // Проверяем успешное создание
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("order.ingredients", hasSize(2))
                .body("order.status", equalTo("done"))
                .body("order.name", notNullValue());
    }

    /**
     * Тест 2: Создание заказа без авторизации
     */
    @Test
    @DisplayName("❌ Создание заказа без авторизации")
    public void createOrderWithoutAuth() {
        // Пытаемся создать заказ без токена (пользователь не создается)
        String[] ingredients = {"61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f"};
        Response response = createOrder(null, ingredients);

        // Проверяем ошибку авторизации
        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    /**
     * Тест 3: Создание заказа с авторизацией без ингредиентов
     */
    @Test
    @DisplayName("❌ Создание заказа с авторизацией без ингредиентов")
    public void createOrderWithAuthWithoutIngredients() {
        // Создаем пользователя
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(email, "password123", name);
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Пытаемся создать заказ без ингредиентов
        Response response = createOrder(createdUserToken, new String[]{});

        // Проверяем ошибку
        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    /**
     * Тест 4: Создание заказа с неверным хешем ингредиентов
     */
    @Test
    @DisplayName("❌ Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHash() {
        // Создаем пользователя
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(email, "password123", name);
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Пытаемся создать заказ с неверными хешами
        String[] invalidIngredients = {"invalid_hash_1", "invalid_hash_2"};
        Response response = createOrder(createdUserToken, invalidIngredients);

        // Проверяем ошибку
        response.then()
                .statusCode(500);
    }

    /**
     * Тест 5: Создание заказа с одним ингредиентом
     */
    @Test
    @DisplayName("✅ Создание заказа с одним ингредиентом")
    public void createOrderWithOneIngredient() {
        // Создаем пользователя
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(email, "password123", name);
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Создаем заказ с одним ингредиентом
        String[] ingredients = {"61c0c5a71d1f82001bdaaa6d"};
        Response response = createOrder(createdUserToken, ingredients);

        // Проверяем успешное создание
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.ingredients", hasSize(1));
    }

    /**
     * Тест 6: Создание заказа с несколькими ингредиентами (более 2)
     */
    @Test
    @DisplayName("✅ Создание заказа с несколькими ингредиентами")
    public void createOrderWithMultipleIngredients() {
        // Создаем пользователя
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(email, "password123", name);
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Создаем заказ с несколькими ингредиентами
        String[] ingredients = {
                "61c0c5a71d1f82001bdaaa6d",
                "61c0c5a71d1f82001bdaaa6f",
                "61c0c5a71d1f82001bdaaa70"
        };
        Response response = createOrder(createdUserToken, ingredients);

        // Проверяем успешное создание
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.ingredients", hasSize(3));
    }
}