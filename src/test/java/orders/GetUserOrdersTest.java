package orders;

import io.qameta.allure.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import user.UserHelper;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;


@DisplayName("Получение списка заказов")
public class GetUserOrdersTest {

    private String createdUserToken;
    private String userEmail;
    private String userName;
    private String[] testIngredients;

    @BeforeEach
    public void setUp() {
        // Явно сбрасываем все переменные перед каждым тестом
        createdUserToken = null;
        userEmail = null;
        userName = null;
        testIngredients = null;
    }

    @AfterEach
    public void tearDown() {
        // Удаляем пользователя только если он был создан в этом тесте
        if (createdUserToken != null) {
            UserHelper.deleteUser(createdUserToken);
        }
        // Дополнительно сбрасываем переменные
        createdUserToken = null;
        userEmail = null;
        userName = null;
        testIngredients = null;
    }


    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void getUserOrdersWithAuth() {
        // 1. Подготовка: создаем пользователя напрямую через UserHelper
        userEmail = UserHelper.generateUniqueEmail();
        userName = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(userEmail, "password123", userName);
        createdUserToken = UserHelper.extractToken(registerResponse);
        testIngredients = TestData.getValidIngredients();

        System.out.println("Создан тестовый пользователь: " + userEmail);

        // 2. Создаем заказ, чтобы у пользователя был хотя бы один заказ
        createTestOrder();

        // 3. Действие: получаем заказы пользователя
        Response response = OrderClient.getUserOrders(createdUserToken);

        // 4. Проверка: успешное получение заказов
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("total", greaterThanOrEqualTo(0))
                .body("totalToday", greaterThanOrEqualTo(0));

        // 5. Дополнительные проверки
        JsonPath jsonPath = response.jsonPath();

        // Проверяем что есть хотя бы один заказ
        List<?> orders = jsonPath.getList("orders");
        assertFalse(orders.isEmpty(), "У пользователя должен быть хотя бы один заказ");

        // Проверяем структуру первого заказа
        assertAll("Проверка структуры заказа",
                () -> assertNotNull(jsonPath.getString("orders[0]._id"), "_id не должно быть null"),
                () -> assertNotNull(jsonPath.getList("orders[0].ingredients"), "ingredients не должно быть null"),
                () -> assertNotNull(jsonPath.getString("orders[0].status"), "status не должно быть null"),
                () -> assertNotNull(jsonPath.getString("orders[0].name"), "name не должно быть null"),
                () -> assertNotNull(jsonPath.getString("orders[0].createdAt"), "createdAt не должно быть null"),
                () -> assertNotNull(jsonPath.getString("orders[0].updatedAt"), "updatedAt не должно быть null"),
                () -> {
                    Integer number = jsonPath.getInt("orders[0].number");
                    assertNotNull(number, "number не должно быть null");
                    assertTrue(number > 0, "number должен быть > 0");
                }
        );

        // Проверяем что total и totalToday - валидные числа
        int total = jsonPath.getInt("total");
        int totalToday = jsonPath.getInt("totalToday");

        assertTrue(total >= 0, "Общее количество заказов должно быть неотрицательным");
        assertTrue(totalToday >= 0, "Количество заказов за сегодня должно быть неотрицательным");
    }


    @Test
    @DisplayName("Получение заказов неавторизованного пользователя")
    public void getUserOrdersWithoutAuth() {
        // Не создаем пользователя! Тест без авторизации.
        // Проверяем, что переменные действительно сброшены
        assertNull(createdUserToken, "Для теста без авторизации токен должен быть null");
        assertNull(userEmail, "Для теста без авторизации email должен быть null");
        assertNull(userName, "Для теста без авторизации имя должно быть null");
        assertNull(testIngredients, "Для теста без авторизации ингредиенты должны быть null");

        // 1. Действие: пытаемся получить заказы без токена
        Response response = OrderClient.getUserOrders(null);

        // 2. Проверка: должна вернуться ошибка 401 или 403
        response.then()
                .statusCode(anyOf(is(401), is(403)))
                .body("success", equalTo(false));

        // 3. Проверяем сообщение об ошибке
        JsonPath jsonPath = response.jsonPath();
        String errorMessage = jsonPath.getString("message");

        assertNotNull(errorMessage, "Должно быть сообщение об ошибке");
        assertTrue(
                errorMessage.toLowerCase().contains("auth") ||
                        errorMessage.toLowerCase().contains("token") ||
                        errorMessage.toLowerCase().contains("access"),
                "Сообщение об ошибке должно указывать на проблему авторизации"
        );

        // 4. Проверяем что нет поля orders в ответе с ошибкой
        assertNull(jsonPath.get("orders"), "При ошибке авторизации поле orders должно отсутствовать");
    }


    @Test
    @DisplayName("Получение заказов пользователя без заказов")

    public void getUserOrdersWhenNoOrdersExist() {
        // 1. Подготовка: создаем пользователя напрямую через UserHelper
        userEmail = UserHelper.generateUniqueEmail();
        userName = UserHelper.generateUniqueName();
        Response registerResponse = UserHelper.registerUser(userEmail, "password123", userName);
        createdUserToken = UserHelper.extractToken(registerResponse);
        testIngredients = TestData.getValidIngredients();

        System.out.println("Создан тестовый пользователь: " + userEmail);

        // 2. Действие: получаем заказы нового пользователя (без создания заказов)
        Response response = OrderClient.getUserOrders(createdUserToken);

        // 3. Проверка: успешный ответ с пустым списком заказов
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", empty())
                .body("total", greaterThanOrEqualTo(0))
                .body("totalToday", greaterThanOrEqualTo(0));

        // 4. Дополнительные проверки
        JsonPath jsonPath = response.jsonPath();
        List<?> orders = jsonPath.getList("orders");

        assertTrue(orders.isEmpty(), "Список заказов должен быть пустым для нового пользователя");

        // 5. Проверяем что total и totalToday равны 0 или положительные
        int total = jsonPath.getInt("total");
        int totalToday = jsonPath.getInt("totalToday");

        assertTrue(total >= 0, "Total должен быть неотрицательным");
        assertTrue(totalToday >= 0, "TotalToday должен быть неотрицательным");
    }

    @Step("Создать тестовый заказ")
    private void createTestOrder() {
        Response response = OrderClient.createOrder(createdUserToken, testIngredients);

        // Проверяем что заказ создался успешно
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));

        System.out.println("Создан тестовый заказ с номером: " + response.path("order.number"));
    }
}