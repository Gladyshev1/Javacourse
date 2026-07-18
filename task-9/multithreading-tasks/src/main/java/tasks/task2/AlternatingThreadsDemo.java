package tasks.task2;

/**
 * Задание 2 (сложность 2).
 * <p>
 * Два потока по очереди выводят своё имя в консоль. Строгое чередование
 * обеспечивается через общий монитор (wait/notify) и флаг "чей сейчас ход".
 */
public class AlternatingThreadsDemo {

    public static void main(String[] args) throws InterruptedException {
        Turnstile turnstile = new Turnstile();
        int rounds = 5; // сколько раз каждый поток выведет своё имя

        Thread first = new Thread(() -> printMyName(turnstile, true, rounds), "Поток-A");
        Thread second = new Thread(() -> printMyName(turnstile, false, rounds), "Поток-B");

        first.start();
        second.start();

        first.join();
        second.join();

        System.out.println("Оба потока завершили работу.");
    }

    private static void printMyName(Turnstile turnstile, boolean isFirst, int rounds) {
        for (int i = 0; i < rounds; i++) {
            turnstile.awaitTurn(isFirst);
            System.out.println(Thread.currentThread().getName());
            turnstile.passTurn();
        }
    }

    /**
     * Простой монитор, который пускает потоки строго по очереди:
     * сначала "первый" поток, потом "второй", и так далее.
     */
    private static class Turnstile {
        private boolean firstTurn = true;

        synchronized void awaitTurn(boolean isFirst) {
            while (firstTurn != isFirst) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        synchronized void passTurn() {
            firstTurn = !firstTurn;
            notifyAll();
        }
    }
}
