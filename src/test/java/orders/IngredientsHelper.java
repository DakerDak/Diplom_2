package orders;

import io.restassured.response.Response;
import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;

public class IngredientsHelper {

    // Метод для получения всех ингредиентов (без авторизации)
    public static Response getAllIngredients() {
        return given()
                .contentType(JSON)
                .when()
                .get("/api/ingredients");
    }

    // Получение ID случайной булки
    public static String getRandomBunId() {
        Response response = getAllIngredients();

        // Проверяем успешность ответа
        response.then().statusCode(200);

        List<String> bunIds = response.jsonPath()
                .getList("data.findAll { it.type == 'bun' }._id");

        if (bunIds == null || bunIds.isEmpty()) {
            throw new RuntimeException("API не вернул ни одной булки");
        }

        return bunIds.get(0);
    }

    // Получение ID случайного основного ингредиента
    public static String getRandomMainIngredientId() {
        Response response = getAllIngredients();

        response.then().statusCode(200);

        List<String> mainIds = response.jsonPath()
                .getList("data.findAll { it.type == 'main' }._id");

        if (mainIds == null || mainIds.isEmpty()) {
            throw new RuntimeException("API не вернул ни одного основного ингредиента");
        }

        return mainIds.get(0);
    }

    // Получение ID случайного соуса
    public static String getRandomSauceId() {
        Response response = getAllIngredients();

        response.then().statusCode(200);

        List<String> sauceIds = response.jsonPath()
                .getList("data.findAll { it.type == 'sauce' }._id");

        if (sauceIds == null || sauceIds.isEmpty()) {
            throw new RuntimeException("API не вернул ни одного соуса");
        }

        return sauceIds.get(0);
    }

    // Получение валидных ингредиентов для заказа (булка + основной)
    public static String[] getValidIngredientsForOrder() {
        return new String[]{
                getRandomBunId(),
                getRandomMainIngredientId()
        };
    }

    // Получение всех ингредиентов определенного типа
    public static List<String> getIngredientsByType(String type) {
        Response response = getAllIngredients();
        response.then().statusCode(200);

        return response.jsonPath()
                .getList("data.findAll { it.type == '" + type + "' }._id");
    }

    // Получение случайного ингредиента (любого типа)
    public static String getRandomIngredientId() {
        Response response = getAllIngredients();
        response.then().statusCode(200);

        List<String> allIds = response.jsonPath().getList("data._id");

        if (allIds == null || allIds.isEmpty()) {
            throw new RuntimeException("API не вернул ни одного ингредиента");
        }

        return allIds.get(0);
    }
}