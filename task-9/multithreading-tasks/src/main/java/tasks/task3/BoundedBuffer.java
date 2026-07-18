package tasks.task3;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Ограниченный по размеру буфер, разделяемый между производителем и
 * потребителем. Потокобезопасен: доступ синхронизирован через intrinsic lock
 * самого объекта, ожидание/пробуждение — через wait()/notifyAll().
 */
public class BoundedBuffer {

    private final Queue<Integer> buffer = new LinkedList<>();
    private final int capacity;

    public BoundedBuffer(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Размер буфера должен быть положительным");
        }
        this.capacity = capacity;
    }

    /**
     * Кладёт значение в буфер. Если буфер полон, поток-производитель
     * блокируется (WAITING), пока потребитель не освободит место.
     */
    public synchronized void put(int value) throws InterruptedException {
        while (buffer.size() == capacity) {
            wait();
        }
        buffer.add(value);
        System.out.println(Thread.currentThread().getName()
                + " положил " + value + " в буфер. Текущий размер: " + buffer.size());
        notifyAll(); // будим потребителей, ждущих данные
    }

    /**
     * Забирает значение из буфера. Если буфер пуст, поток-потребитель
     * блокируется (WAITING), пока производитель не положит данные.
     */
    public synchronized int take() throws InterruptedException {
        while (buffer.isEmpty()) {
            wait();
        }
        int value = buffer.poll();
        System.out.println(Thread.currentThread().getName()
                + " забрал " + value + " из буфера. Текущий размер: " + buffer.size());
        notifyAll(); // будим производителей, ждущих место
        return value;
    }
}
