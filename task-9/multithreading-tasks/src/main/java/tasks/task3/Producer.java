package tasks.task3;

import java.util.Random;

/**
 * Производитель: генерирует случайные числа и кладёт их в общий буфер.
 */
public class Producer implements Runnable {

    private final BoundedBuffer buffer;
    private final int itemsToProduce;
    private final Random random = new Random();

    public Producer(BoundedBuffer buffer, int itemsToProduce) {
        this.buffer = buffer;
        this.itemsToProduce = itemsToProduce;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < itemsToProduce; i++) {
                int value = random.nextInt(100);
                buffer.put(value);
                Thread.sleep(random.nextInt(200)); // имитация времени на "производство"
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(Thread.currentThread().getName() + " прерван.");
        }
    }
}
