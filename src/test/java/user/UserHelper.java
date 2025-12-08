package user;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.qameta.allure.Step;

import static io.restassured.RestAssured.given;

public class UserHelper {

    private static final String BASE_URL = "https://stellarburgers.education-services.ru";

    static {
        RestAssured.baseURI = BASE_URL;
    }


    @Step("Регистрация пользователя с email: {email}, name: {name}")
    public static Response registerUser(String email, String password, String name) {
        String requestBody = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\", \"name\": \"%s\"}",
                email, password, name
        );

        return given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/api/auth/register");
    }

    @Step("Авторизация пользователя с email: {email}")
    public static Response loginUser(String email, String password) {
        String requestBody = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\"}",
                email, password
        );

        return given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/api/auth/login");
    }

    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken) {
        // Токен уже содержит "Bearer ", используем как есть
        Response response = given()
                .header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user");

        // Логирование результата удаления
        int statusCode = response.getStatusCode();
        if (statusCode == 202 || statusCode == 200) {
            System.out.println("Пользователь успешно удален");
        } else {
            System.out.println("Ошибка при удалении пользователя: статус " + statusCode);
        }

        return response;
    }


    @Step("Генерация уникального email")
    public static String generateUniqueEmail() {
        return "test" + System.currentTimeMillis() + "@test.ru";
    }


    @Step("Генерация уникального имени")
    public static String generateUniqueName() {
        return "User" + System.currentTimeMillis();
    }


    @Step("Извлечение токена из ответа")
    public static String extractToken(Response response) {
        return response.path("accessToken");
    }


    @Step("Извлечение email из ответа")
    public static String extractUserEmail(Response response) {
        return response.path("user.email");
    }


    @Step("Извлечение имени из ответа")
    public static String extractUserName(Response response) {
        return response.path("user.name");
    }
}