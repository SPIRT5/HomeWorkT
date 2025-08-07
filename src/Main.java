import java.util.Random;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {

    private static final int TEXTS = 10_000;
    private static final int TEXT_LENGTH = 100_000;
    private static final String LETTERS = "abc";
    private static final int QUEUE_CAPACITY = 100;

    private static final BlockingQueue<String> queueA = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private static final BlockingQueue<String> queueB = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private static final BlockingQueue<String> queueC = new ArrayBlockingQueue<>(QUEUE_CAPACITY);

    public static void main(String[] args) {
        Thread generator = new Thread(() -> {
            try {
                for (int i = 0; i < TEXTS; i++) {
                    String text = generateText(LETTERS, TEXT_LENGTH);
                    queueA.put(text);
                    queueB.put(text);
                    queueC.put(text);
                }
                // Сигналы завершения — специальные значения (можно null или текст "END")
                queueA.put("END");
                queueB.put("END");
                queueC.put("END");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        Thread counterA = new Thread(() -> processQueue(queueA, 'a'));
        Thread counterB = new Thread(() -> processQueue(queueB, 'b'));
        Thread counterC = new Thread(() -> processQueue(queueC, 'c'));

        generator.start();
        counterA.start();
        counterB.start();
        counterC.start();
    }

    public static void processQueue(BlockingQueue<String> queue, char targetChar) {
        int maxCount = 0;
        String maxText = null;

        try {
            while (true) {
                String text = queue.take();
                if (text.equals("END")) break;

                int count = countChar(text, targetChar);
                if (count > maxCount) {
                    maxCount = count;
                    maxText = text;
                }
            }
            System.out.println("Максимальное количество символов '" + targetChar + "': " + maxCount);
            // Можно не выводить сам текст, чтобы не загромождать консоль
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static int countChar(String text, char ch) {
        int count = 0;
        for (char c : text.toCharArray()) {
            if (c == ch) count++;
        }
        return count;
    }

    public static String generateText(String letters, int length) {
        Random random = new Random();
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < length; i++) {
            text.append(letters.charAt(random.nextInt(letters.length())));
        }
        return text.toString();
    }
}
