package user;


import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;

@DisplayName("Регистрация пользователя")
public class CreateUserTest {

    private String createdUserToken;

    @BeforeEach
    public void prepareTest() {
        createdUserToken = null;
    }

    @AfterEach
    public void cleanupAfterTest() {
        if (createdUserToken != null) {
            UserHelper.deleteUser(createdUserToken);
        }
    }


    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    public void createUniqueUserSuccess() {
        // Подготовка данных с использованием генератора уникальных имен
        String email = UserHelper.generateUniqueEmail();
        String password = "1234567";
        String name = UserHelper.generateUniqueName(); // Используем генерацию уникального имени

        // Выполнение запроса
        Response response = UserHelper.registerUser(email, password, name);
        createdUserToken = UserHelper.extractToken(response);

        // Полная проверка тела ответа
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(name))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", matchesPattern("^[a-f0-9]+$"));
    }


    @Test
    @DisplayName("Ошибка: регистрация уже существующего пользователя")
    public void createExistingUserError() {
        // Сначала создаем пользователя с уникальным именем
        String email = UserHelper.generateUniqueEmail();
        String password = "1234567";
        String name = UserHelper.generateUniqueName(); // Используем генерацию уникального имени

        // Первая регистрация (успешная)
        Response firstResponse = UserHelper.registerUser(email, password, name);
        createdUserToken = UserHelper.extractToken(firstResponse);

        // Вторая попытка регистрации (должна быть ошибка)
        Response secondResponse = UserHelper.registerUser(email, password, name);

        // Проверка тела ответа при ошибке
        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"))
                .body("accessToken", nullValue())
                .body("refreshToken", nullValue())
                .body("user", nullValue());
    }


    @Test
    @DisplayName("Ошибка: регистрация без email")
    public void createUserWithoutEmailError() {
        String name = UserHelper.generateUniqueName(); // Используем генерацию уникального имени
        Response response = UserHelper.registerUser("", "1234567", name);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", notNullValue());
    }


    @Test
    @DisplayName("Ошибка: регистрация без пароля")
    public void createUserWithoutPasswordError() {
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName(); // Используем генерацию уникального имени
        Response response = UserHelper.registerUser(email, "", name);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", notNullValue());
    }


    @Test
    @DisplayName("Ошибка: регистрация без имени")
    public void createUserWithoutNameError() {
        String email = UserHelper.generateUniqueEmail();
        Response response = UserHelper.registerUser(email, "1234567", "");

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", notNullValue());
    }
}