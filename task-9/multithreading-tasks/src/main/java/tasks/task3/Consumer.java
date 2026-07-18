package tasks.task3;

import java.util.Random;

/**
 * Потребитель: забирает числа из общего буфера и "обрабатывает" их.
 */
public class Consumer implements Runnable {

    private final BoundedBuffer buffer;
    private final int itemsToConsume;
    private final Random random = new Random();

    public Consumer(BoundedBuffer buffer, int itemsToConsume) {
        this.buffer = buffer;
        this.itemsToConsume = itemsToConsume;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < itemsToConsume; i++) {
                buffer.take();
                Thread.sleep(random.nextInt(300)); // имитация времени на "обработку"
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(Thread.currentThread().getName() + " прерван.");
        }
    }
}
