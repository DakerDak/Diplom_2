package user;


import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static org.hamcrest.Matchers.*;


@DisplayName("Вход по логину")
public class LoginUserTest {

    private String createdUserToken;
    private static final String PASSWORD = "1234567";

    @AfterEach
    public void cleanupAfterTest() {
        if (createdUserToken != null) {
            UserHelper.deleteUser(createdUserToken);
        }
    }

    @Test
    @DisplayName("Успешный логин существующего пользователя")
    public void successfulLoginTest() {
        String email = UserHelper.generateUniqueEmail();
        String name = UserHelper.generateUniqueName();

        // Регистрация
        Response registerResponse = UserHelper.registerUser(email, PASSWORD, name);
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Логин
        Response loginResponse = UserHelper.loginUser(email, PASSWORD);

        // Проверки
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(name));

        // Простые проверки через helper методы
        Assertions.assertEquals(email, UserHelper.extractUserEmail(loginResponse));
        Assertions.assertEquals(name, UserHelper.extractUserName(loginResponse));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void loginWithWrongPasswordTest() {
        String email = UserHelper.generateUniqueEmail();

        // Регистрация
        Response registerResponse = UserHelper.registerUser(email, PASSWORD, "TestUser");
        createdUserToken = UserHelper.extractToken(registerResponse);

        // Логин с неправильным паролем
        Response loginResponse = UserHelper.loginUser(email, "wrongpass");

        // Проверки
        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с несуществующим email")
    public void loginWithNonExistentEmailTest() {
        String nonExistentEmail = UserHelper.generateUniqueEmail();
        Response loginResponse = UserHelper.loginUser(nonExistentEmail, PASSWORD);

        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин без email")
    public void loginWithoutEmailTest() {
        String email = UserHelper.generateUniqueEmail();

        Response registerResponse = UserHelper.registerUser(email, PASSWORD, "TestUser");
        createdUserToken = UserHelper.extractToken(registerResponse);

        Response loginResponse = UserHelper.loginUser("", PASSWORD);

        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}