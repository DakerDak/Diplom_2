package orders;

public class TestData {
    // Ингредиенты
    public static final String BUN_ID = "61c0c5a71d1f82001bdaaa6d";
    public static final String BUN_NAME = "Флюоресцентная булка R2-D3";
    public static final int BUN_PRICE = 988;

    public static final String MEAT_ID = "61c0c5a71d1f82001bdaaa6f";
    public static final String MEAT_NAME = "Мясо бессмертных моллюсков Protostomia";
    public static final int MEAT_PRICE = 1337;

    public static final int TOTAL_PRICE = BUN_PRICE + MEAT_PRICE;

    // Сообщения об ошибках
    public static final String INGREDIENTS_REQUIRED_MESSAGE = "Ingredient ids must be provided";

    // Тестовые комбинации ингредиентов
    public static String[] getValidIngredients() {
        return new String[]{BUN_ID, MEAT_ID};
    }

    public static String[] getInvalidIngredients() {
        return new String[]{"invalid_hash_1", "invalid_hash_2"};
    }

    public static String[] getEmptyIngredients() {
        return new String[]{};
    }
}
