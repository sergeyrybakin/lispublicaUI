package utils;

import net.datafaker.Faker;

import java.util.Random;

public class RandomUtils {  // генератор случайных данных
    private static final Faker FAKER = new Faker();
    private static final Random RANDOM = new Random();

    public static String getRandomUserName() {
        return FAKER.credentials().username() + getRandomString(4);
    }

    public static String getRandomString(int length) {
        String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < length; i++)
            result.append(LETTERS.charAt(RANDOM.nextInt(LETTERS.length())));

        return result.toString();
    }
}
