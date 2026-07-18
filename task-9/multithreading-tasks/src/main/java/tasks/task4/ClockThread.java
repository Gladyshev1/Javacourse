package tasks.task4;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Задание 4 (сложность 2).
 * <p>
 * Служебный поток, который каждые n секунд выводит текущее системное время.
 * Значение n задаётся через конструктор.
 * <p>
 * Поток помечен как daemon (не мешает JVM завершиться), а также
 * поддерживает корректную остановку через {@link #stopClock()}
 * (используется interrupt(), чтобы прервать текущий Thread.sleep()).
 */
public class ClockThread extends Thread {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final int intervalSeconds;
    private volatile boolean running = true;

    public ClockThread(int intervalSeconds) {
        super("Clock-Thread");
        if (intervalSeconds <= 0) {
            throw new IllegalArgumentException("Интервал должен быть положительным числом секунд");
        }
        this.intervalSeconds = intervalSeconds;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (running) {
            System.out.println("[" + getName() + "] системное время: "
                    + LocalDateTime.now().format(FORMATTER));
            try {
                Thread.sleep(intervalSeconds * 1000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
        System.out.println("[" + getName() + "] остановлен.");
    }

    /** Корректно останавливает поток (прерывает ожидание, если оно идёт). */
    public void stopClock() {
        running = false;
        interrupt();
    }
}
