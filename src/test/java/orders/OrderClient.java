package orders;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class OrderClient {
    private static final String BASE_URL = "https://stellarburgers.education-services.ru";

    @Step("Создать заказ")
    public static Response createOrder(String token, String[] ingredients) {
        String ingredientsJson = buildIngredientsJson(ingredients);

        var requestSpec = given()
                .baseUri(BASE_URL)
                .contentType("application/json");

        if (token != null && !token.isEmpty()) {
            requestSpec.header("Authorization", token);
        }

        return requestSpec
                .body(ingredientsJson)
                .when()
                .post("/api/orders");
    }

    @Step("Получить заказы пользователя")
    public static Response getUserOrders(String token) {
        var requestSpec = given()
                .baseUri(BASE_URL)
                .contentType("application/json");

        if (token != null && !token.isEmpty()) {
            requestSpec.header("Authorization", token);
        }

        return requestSpec
                .when()
                .get("/api/orders");
    }


    private static String buildIngredientsJson(String[] ingredients) {
        if (ingredients == null || ingredients.length == 0) {
            return "{\"ingredients\": []}";
        }

        StringBuilder jsonBuilder = new StringBuilder("{\"ingredients\": [");
        for (int i = 0; i < ingredients.length; i++) {
            jsonBuilder.append("\"").append(ingredients[i]).append("\"");
            if (i < ingredients.length - 1) {
                jsonBuilder.append(",");
            }
        }
        jsonBuilder.append("]}");
        return jsonBuilder.toString();
    }
}