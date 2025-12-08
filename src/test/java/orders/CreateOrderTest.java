package orders;

import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import user.UserHelper;


@DisplayName("Создание заказа")
public class CreateOrderTest {

    private String createdUserToken;
    private String userEmail;
    private String userName;

    @BeforeEach
    public void setUp() {
        // Явно сбрасываем все переменные перед каждым тестом
        // Это гарантирует, что тесты не зависят друг от друга
        createdUserToken = null;
        userEmail = null;
        userName = null;
    }

    @AfterEach
    public void tearDown() {
        // Удаляем пользователя только если он был создан в этом тесте
        if (createdUserToken != null) {
            UserHelper.deleteUser(createdUserToken);
        }
        // Дополнительно сбрасываем переменные после теста
        createdUserToken = null;
        userEmail = null;
        userName = null;
    }


    @Step("Создать тестового пользователя")
    private void createTestUser() {
        // Генерируем уникальные данные для каждого теста
        userEmail = UserHelper.generateUniqueEmail();
        userName = UserHelper.generateUniqueName();

        Response registerResponse = UserHelper.registerUser(userEmail, "password123", userName);
        createdUserToken = UserHelper.extractToken(registerResponse);

        System.out.println("Создан тестовый пользователь: " + userEmail);
    }


    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredients() {
        // 1. Подготовка: создаем пользователя для этого теста
        createTestUser();

        // 2. Действие: создаем заказ с авторизацией
        Response response = OrderClient.createOrder(
                createdUserToken,
                TestData.getValidIngredients()
        );

        // 3. Проверка: заказ должен создаться успешно
        OrderAssertions.assertOrderCreatedSuccessfully(response, userEmail, userName);
    }


    @Test
    @DisplayName("Создание заказа без авторизации с ингредиентами")
    public void createOrderWithoutAuthWithIngredients() {
        // ВАЖНО: Не создаем пользователя! Тест без авторизации.
        // Проверяем, что переменные действительно сброшены
        Assertions.assertNull(createdUserToken, "Для теста без авторизации токен должен быть null");
        Assertions.assertNull(userEmail, "Для теста без авторизации email должен быть null");
        Assertions.assertNull(userName, "Для теста без авторизации имя должно быть null");

        // 1. Действие: создаем заказ без токена авторизации
        Response response = OrderClient.createOrder(
                null, // null токен = без авторизации
                TestData.getValidIngredients()
        );

        // 2. Проверка: заказ создается, но без деталей пользователя
        OrderAssertions.assertOrderCreatedWithoutAuth(response);

        // 3. Очистка: пользователя не создавали, удалять нечего
    }


    @Test
    @DisplayName("Создание заказа с авторизацией без ингредиентов")
    public void createOrderWithAuthWithoutIngredients() {
        // 1. Подготовка: создаем пользователя для этого теста
        createTestUser();

        // 2. Действие: пытаемся создать заказ без ингредиентов
        Response response = OrderClient.createOrder(
                createdUserToken,
                TestData.getEmptyIngredients() // пустой массив ингредиентов
        );

        // 3. Проверка: должна вернуться ошибка 400
        OrderAssertions.assertIngredientsRequiredError(response);
    }


    @Test
    @DisplayName("Создание заказа без авторизации и без ингредиентов")
    public void createOrderWithoutAuthAndWithoutIngredients() {
        // ВАЖНО: Не создаем пользователя! Тест без авторизации.
        // Проверяем, что переменные сброшены
        Assertions.assertNull(createdUserToken, "Токен должен быть null для теста без авторизации");

        // 1. Действие: пытаемся создать заказ без токена и без ингредиентов
        Response response = OrderClient.createOrder(
                null, // без авторизации
                TestData.getEmptyIngredients() // без ингредиентов
        );

        // 2. Проверка: должна вернуться ошибка 400
        OrderAssertions.assertIngredientsRequiredError(response);

        // 3. Очистка: пользователя не создавали
    }


    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHash() {
        // 1. Подготовка: создаем пользователя для этого теста
        createTestUser();

        // 2. Действие: пытаемся создать заказ с несуществующими ингредиентами
        Response response = OrderClient.createOrder(
                createdUserToken,
                TestData.getInvalidIngredients() // невалидные ID
        );

        // 3. Проверка: должна вернуться ошибка 500
        OrderAssertions.assertInvalidIngredientsError(response);
    }
}