package tasks.task3;

/**
 * Задание 3 (сложность 5).
 * <p>
 * Демонстрация классической задачи "производитель-потребитель" с
 * ограниченным разделяемым буфером. Производитель генерирует случайные
 * числа и кладёт их в буфер; потребитель забирает их оттуда. Если буфер
 * пуст, потребитель ждёт; если буфер полон, производитель ждёт.
 */
public class ProducerConsumerDemo {

    public static void main(String[] args) throws InterruptedException {
        final int bufferCapacity = 5;
        final int itemsCount = 15;

        BoundedBuffer buffer = new BoundedBuffer(bufferCapacity);

        Thread producer = new Thread(new Producer(buffer, itemsCount), "Производитель");
        Thread consumer = new Thread(new Consumer(buffer, itemsCount), "Потребитель");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("Готово: все элементы произведены и потреблены.");
    }
}
