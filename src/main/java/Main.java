import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static AtomicInteger len3 = new AtomicInteger();
    private static AtomicInteger len4 = new AtomicInteger();
    private static AtomicInteger len5 = new AtomicInteger();

    public static void main(String[] args) {
        Random random = new Random();
        String[] texts = new String[100_000];

        for (int i = 0; i < texts.length; i++) {
            texts[i] = generateText("abc", 3 + random.nextInt(3));
        }

        try (ExecutorService es = Executors.newCachedThreadPool()) {
            es.execute(
                    () -> {
                        for (int i = 0; i < texts.length; i++) {
                            String str = texts[i];
                            String reversedStr = new StringBuilder(str).reverse().toString();

                            if (str.equals(reversedStr)) {
                                getCounter(str.length()).addAndGet(1);
                            }
                        }
                    }
            );

            es.execute(
                    () -> {
                        for (int i = 0; i < texts.length; i++) {
                            String str = texts[i];
                            boolean criteria = true;

                            for (int j = 1; j < str.length(); j++) {
                                if (str.charAt(j) != str.charAt(j - 1)) {
                                    criteria = false;

                                    break;
                                }
                            }

                            if (criteria) {
                                getCounter(str.length()).addAndGet(1);
                            }
                        }
                    }
            );

            es.execute(
                    () -> {
                        for (int i = 0; i < texts.length; i++) {
                            String str = texts[i];
                            boolean criteria = true;

                            for (int j = 1; j < str.length(); j++) {
                                if (str.charAt(j) < str.charAt(j - 1)) {
                                    criteria = false;

                                    break;
                                }
                            }

                            if (criteria) {
                                getCounter(str.length()).addAndGet(1);
                            }
                        }
                    }
            );
        }

        System.out.printf("Красивых слов с длиной %d: %d шт\n", 3, getCounter(3).get());
        System.out.printf("Красивых слов с длиной %d: %d шт\n", 4, getCounter(4).get());
        System.out.printf("Красивых слов с длиной %d: %d шт\n", 5, getCounter(5).get());
    }

    private static AtomicInteger getCounter(int strLength) {
        switch (strLength) {
            case 3:
                return len3;
            case 4:
                return len4;
            case 5:
                return len5;
        }

        throw new IllegalArgumentException(String.format("getCounter() should receive length: 3/4/5; received: %d", strLength));
    }

    private static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}
