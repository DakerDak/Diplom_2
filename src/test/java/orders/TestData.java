package orders;

import io.restassured.response.Response;
import java.util.List;

public class TestData {

    // Сообщения об ошибках
    public static final String INGREDIENTS_REQUIRED_MESSAGE = "Ingredient ids must be provided";

    // Кэшированные ингредиенты (чтобы не делать запрос каждый раз)
    private static List<String> cachedBunIds;
    private static List<String> cachedMainIds;
    private static List<String> cachedSauceIds;

    // Инициализация кэша
    private static void initCacheIfNeeded() {
        if (cachedBunIds == null) {
            Response response = IngredientsHelper.getAllIngredients();
            response.then().statusCode(200);

            cachedBunIds = response.jsonPath()
                    .getList("data.findAll { it.type == 'bun' }._id");
            cachedMainIds = response.jsonPath()
                    .getList("data.findAll { it.type == 'main' }._id");
            cachedSauceIds = response.jsonPath()
                    .getList("data.findAll { it.type == 'sauce' }._id");

            if (cachedBunIds.isEmpty()) {
                throw new RuntimeException("В системе нет доступных булок");
            }
            if (cachedMainIds.isEmpty()) {
                throw new RuntimeException("В системе нет основных ингредиентов");
            }
        }
    }

    // Методы для получения ингредиентов

    public static String[] getValidIngredients() {
        initCacheIfNeeded();
        return new String[]{cachedBunIds.get(0), cachedMainIds.get(0)};
    }

    public static String getBunId() {
        initCacheIfNeeded();
        return cachedBunIds.get(0);
    }

    public static String getMainIngredientId() {
        initCacheIfNeeded();
        return cachedMainIds.get(0);
    }

    public static String getSauceId() {
        initCacheIfNeeded();
        if (cachedSauceIds.isEmpty()) {
            return getMainIngredientId(); // fallback
        }
        return cachedSauceIds.get(0);
    }

    public static String[] getEmptyIngredients() {
        return new String[]{};
    }

    public static String[] getInvalidIngredients() {
        return new String[]{"invalid_hash_1", "invalid_hash_2"};
    }

    // Получить случайный невалидный хеш (для тестов с несуществующими ингредиентами)
    public static String getInvalidIngredientHash() {
        return "invalid_" + System.currentTimeMillis();
    }
}