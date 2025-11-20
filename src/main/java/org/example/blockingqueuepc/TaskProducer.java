package org.example.blockingqueuepc;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Компонент-Producer, который генерирует задачи и кладёт их в BlockingQueue.
 */
public class TaskProducer implements Runnable {

    private final int producerId;
    private final BlockingQueue<Task> queue;
    private final int tasksToProduce;

    public TaskProducer(int producerId, BlockingQueue<Task> queue, int tasksToProduce) {
        this.producerId = producerId;
        this.queue = queue;
        this.tasksToProduce = tasksToProduce;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        log("Старт продюсера в потоке " + threadName);

        for (int i = 0; i < tasksToProduce; i++) {
            String url = "https://example.com/page?producer=" + producerId + "&task=" + i;
            Task task = Task.regular(url);
            try {
                // put() блокируется, если очередь заполнена
                queue.put(task);
                log("Поставлена задача: " + task.getPayload());
                // небольшая пауза, чтобы имитировать неравномерную генерацию задач
                TimeUnit.MILLISECONDS.sleep(ThreadLocalRandom.current().nextInt(100, 300));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log("Продюсер был прерван");
                break;
            }
        }

        log("Продюсер завершил работу");
    }

    private void log(String message) {
        System.out.printf("[Producer-%d | %s] %s%n",
                producerId, Thread.currentThread().getName(), message);
    }
}
