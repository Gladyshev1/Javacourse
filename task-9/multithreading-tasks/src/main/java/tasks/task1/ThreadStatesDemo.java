package tasks.task1;

/**
 * Задание 1 (сложность 3).
 * <p>
 * Создаём поток и последовательно проводим его через все шесть состояний
 * из {@link Thread.State}: NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING,
 * TERMINATED — и выводим каждое из них в консоль.
 * <p>
 * Идея демонстрации:
 * <ol>
 *   <li>NEW — состояние потока сразу после создания, до вызова start().</li>
 *   <li>RUNNABLE — состояние сразу после start(), пока поток либо выполняется,
 *       либо готов к выполнению планировщиком ОС.</li>
 *   <li>BLOCKED — демонстрационный поток пытается войти в synchronized-блок,
 *       монитор которого уже занят другим потоком (blocker).</li>
 *   <li>WAITING — внутри synchronized-блока поток вызывает Object.wait()
 *       без таймаута и ждёт notify() от главного потока.</li>
 *   <li>TIMED_WAITING — после пробуждения поток вызывает Thread.sleep(...)
 *       с конкретным таймаутом.</li>
 *   <li>TERMINATED — состояние после завершения метода run().</li>
 * </ol>
 * Примечание: моменты снятия состояний синхронизированы через паузы
 * (Thread.sleep) в главном потоке. Это стандартный учебный приём для такой
 * демонстрации: гарантии scheduler'а ОС отсутствуют, но на практике окна
 * ожидания достаточно велики, чтобы главный поток гарантированно "застал"
 * нужное состояние.
 */
public class ThreadStatesDemo {

    /** Монитор, за который "борются" blocker и demo (для показа BLOCKED). */
    private static final Object LOCK_FOR_BLOCKING = new Object();

    /** Монитор, на котором demo-поток ожидает через wait() (для показа WAITING). */
    private static final Object LOCK_FOR_WAITING = new Object();

    public static void main(String[] args) throws InterruptedException {

        Thread blocker = new Thread(ThreadStatesDemo::blockerJob, "Blocker-Thread");
        Thread demo = new Thread(ThreadStatesDemo::demoJob, "Demo-Thread");

        // 1. NEW: поток создан, но ещё не запущен
        System.out.println("1) " + demo.getState() + "  — сразу после создания потока (до start())");

        blocker.start();
        // даём blocker'у время захватить LOCK_FOR_BLOCKING
        Thread.sleep(100);

        demo.start();
        // сразу после старта поток либо выполняется, либо готов к выполнению;
        // проверяем состояние без задержки, пока demo ещё занят "разогревом"
        // (небольшим циклом в начале demoJob) и не успел упереться в занятый монитор
        System.out.println("2) " + demo.getState() + "  — сразу после start()");

        // demo сейчас пытается зайти в synchronized(LOCK_FOR_BLOCKING),
        // который занят blocker'ом -> BLOCKED
        Thread.sleep(200);
        System.out.println("3) " + demo.getState() + "  — demo пытается войти в занятый монитор (blocker удерживает LOCK)");

        // ждём, пока blocker освободит LOCK_FOR_BLOCKING (сам заснёт ~800мс) и
        // demo перейдёт к Object.wait() без таймаута
        Thread.sleep(900);
        System.out.println("4) " + demo.getState() + "  — demo ожидает в Object.wait() без таймаута");

        // будим demo — после этого он войдёт в Thread.sleep(500) -> TIMED_WAITING
        synchronized (LOCK_FOR_WAITING) {
            LOCK_FOR_WAITING.notify();
        }
        Thread.sleep(100);
        System.out.println("5) " + demo.getState() + "  — demo выполняет Thread.sleep(500) с таймаутом");

        // ждём полного завершения потока
        demo.join();
        System.out.println("6) " + demo.getState() + "  — run() завершён, поток мёртв");

        blocker.join();
    }

    private static void blockerJob() {
        synchronized (LOCK_FOR_BLOCKING) {
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void demoJob() {
        // Небольшой "разогрев" без обращения к монитору — чтобы у главного
        // потока было время увидеть состояние RUNNABLE до захода в synchronized
        long sum = 0;
        for (int i = 0; i < 5_000_000; i++) {
            sum += i;
        }
        if (sum < 0) {
            System.out.println(sum); // недостижимо, нужно только чтобы JIT не выкинул цикл
        }

        // Попытка входа в занятый монитор -> BLOCKED, пока blocker не выйдет
        synchronized (LOCK_FOR_BLOCKING) {
            // ничего не делаем, просто демонстрируем захват после ожидания
        }

        // Ожидание без таймаута -> WAITING, пока главный поток не вызовет notify()
        synchronized (LOCK_FOR_WAITING) {
            try {
                LOCK_FOR_WAITING.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // Ожидание с таймаутом -> TIMED_WAITING
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        // после выхода из run() поток перейдёт в TERMINATED
    }
}
