package tasks.task4;

/**
 * Демонстрация работы {@link ClockThread}: запускаем служебный поток
 * с интервалом в 2 секунды, даём ему поработать некоторое время
 * и корректно останавливаем.
 */
public class ClockThreadDemo {

    public static void main(String[] args) throws InterruptedException {
        ClockThread clock = new ClockThread(2); // выводить время каждые 2 секунды
        clock.start();

        // даём часам поработать ~7 секунд (несколько срабатываний)
        Thread.sleep(7000);

        clock.stopClock();
        clock.join();

        System.out.println("Главный поток завершил работу.");
    }
}
