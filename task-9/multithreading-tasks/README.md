# Многопоточность в Java — практические задания

Проект собран под Maven (`pom.xml`), исходники — в `src/main/java/tasks`.
Каждое задание — отдельный пакет с точкой входа `main()`, которую можно
запустить напрямую (из IDE или через `java -cp ...`).

## Структура

```
src/main/java/tasks/
├── task1/
│   └── ThreadStatesDemo.java        — задание 1
├── task2/
│   └── AlternatingThreadsDemo.java  — задание 2
├── task3/
│   ├── BoundedBuffer.java           — задание 3
│   ├── Producer.java
│   ├── Consumer.java
│   └── ProducerConsumerDemo.java
└── task4/
    ├── ClockThread.java             — задание 4
    └── ClockThreadDemo.java
```

## Задание 1 (сложность 3). `tasks.task1.ThreadStatesDemo`

Создаётся поток и проводится через все шесть состояний `Thread.State`:
`NEW → RUNNABLE → BLOCKED → WAITING → TIMED_WAITING → TERMINATED`.
Каждое состояние выводится в консоль главным потоком в момент, когда
демонстрационный поток гарантированно в нём находится:

* **NEW** — до вызова `start()`.
* **RUNNABLE** — сразу после `start()`, пока поток выполняет "разогревочный"
  цикл, не обращаясь к монитору.
* **BLOCKED** — поток пытается войти в `synchronized`-блок, монитор которого
  уже занят другим потоком (`blocker`).
* **WAITING** — поток вызывает `Object.wait()` без таймаута и ждёт `notify()`.
* **TIMED_WAITING** — после пробуждения поток вызывает `Thread.sleep(500)`.
* **TERMINATED** — после завершения `run()`.

Запуск:
```
java -cp target/classes tasks.task1.ThreadStatesDemo
```

## Задание 2 (сложность 2). `tasks.task2.AlternatingThreadsDemo`

Два потока (`Поток-A` и `Поток-B`) строго по очереди выводят своё имя в
консоль 5 раз каждый. Чередование реализовано через общий монитор
(`wait()`/`notifyAll()`) и флаг "чей сейчас ход" — гонок и пропусков хода
не возникает.

## Задание 3 (сложность 5). `tasks.task3.ProducerConsumerDemo`

Классическая задача "производитель-потребитель":

* `BoundedBuffer` — потокобезопасный ограниченный буфер (`capacity = 5`),
  синхронизация через `synchronized`/`wait()`/`notifyAll()`.
* `Producer` — генерирует случайные числа и кладёт их в буфер; если буфер
  полон — ждёт освобождения места.
* `Consumer` — забирает числа из буфера; если буфер пуст — ждёт появления
  данных.

Оба потока работают параллельно 15 циклов; размер буфера в логах никогда
не превышает заданный лимит.

## Задание 4 (сложность 2). `tasks.task4.ClockThreadDemo`

`ClockThread extends Thread` — служебный (daemon) поток, который каждые
`n` секунд (значение передаётся через конструктор) выводит текущее
системное время. Поддерживает корректную остановку через `stopClock()`
(использует `interrupt()`, чтобы прервать `Thread.sleep`).

## Сборка и запуск через Maven

```
mvn compile
mvn exec:java -Dexec.mainClass="tasks.task1.ThreadStatesDemo"
mvn exec:java -Dexec.mainClass="tasks.task2.AlternatingThreadsDemo"
mvn exec:java -Dexec.mainClass="tasks.task3.ProducerConsumerDemo"
mvn exec:java -Dexec.mainClass="tasks.task4.ClockThreadDemo"
```

(либо просто скомпилировать через `javac` и запускать классы напрямую —
см. примеры команд в описаниях заданий выше).
