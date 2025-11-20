package org.example.blockingqueuepc;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Компонент-Consumer, который забирает задачи из BlockingQueue и обрабатывает их.
 * Обработка имитирует скачивание страницы и парсинг заголовка.
 */
public class TaskConsumer implements Runnable {

    private final int consumerId;
    private final BlockingQueue<Task> queue;

    public TaskConsumer(int consumerId, BlockingQueue<Task> queue) {
        this.consumerId = consumerId;
        this.queue = queue;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        log("Старт консюмера в потоке " + threadName);

        try {
            while (true) {
                // take() блокируется, если очередь пуста
                Task task = queue.take();

                if (task.isPoisonPill()) {
                    log("Получен POISON_PILL — консюмер завершает работу");
                    break;
                }

                processTask(task);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log("Консюмер был прерван");
        }

        log("Консюмер остановлен");
    }

    private void processTask(Task task) throws InterruptedException {
        log("Начата обработка задачи " + task.getId() + " (" + task.getPayload() + ")");
        // имитация скачивания страницы и парсинга заголовка
        TimeUnit.MILLISECONDS.sleep(ThreadLocalRandom.current().nextInt(200, 500));
        String fakeTitle = "Title for " + task.getPayload();
        log("Завершена обработка задачи " + task.getId() + ", заголовок: " + fakeTitle);
    }

    private void log(String message) {
        System.out.printf("[Consumer-%d | %s] %s%n",
                consumerId, Thread.currentThread().getName(), message);
    }
}
