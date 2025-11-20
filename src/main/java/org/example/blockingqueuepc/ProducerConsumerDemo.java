    package org.example.blockingqueuepc;

    import java.util.ArrayList;
    import java.util.List;
    import java.util.concurrent.ArrayBlockingQueue;
    import java.util.concurrent.BlockingQueue;

    /**
     * Демонстрация шаблона Producer-Consumer с использованием BlockingQueue.
     *
     * Программа имитирует сервер задач:
     * - несколько производителей генерируют задачи (URL-адреса);
     * - несколько потребителей забирают задачи из очереди и «обрабатывают» их.
     */
    public class ProducerConsumerDemo {

        public static void main(String[] args) throws InterruptedException {
            int queueCapacity = 10;
            int producersCount = 3;
            int consumersCount = 4;
            int tasksPerProducer = 10;

            BlockingQueue<Task> queue = new ArrayBlockingQueue<>(queueCapacity);

            System.out.println("=== Старт демонстрации Producer-Consumer с BlockingQueue ===");
            System.out.println("Размер очереди: " + queueCapacity);
            System.out.println("Продюсеров: " + producersCount + ", консюмеров: " + consumersCount);
            System.out.println("Задач на продюсера: " + tasksPerProducer);
            System.out.println();

            // Создаём и запускаем консюмеров
            List<Thread> consumerThreads = new ArrayList<>();
            for (int i = 0; i < consumersCount; i++) {
                Thread t = new Thread(new TaskConsumer(i, queue), "consumer-" + i);
                consumerThreads.add(t);
                t.start();
            }

            // Создаём и запускаем продюсеров
            List<Thread> producerThreads = new ArrayList<>();
            for (int i = 0; i < producersCount; i++) {
                Thread t = new Thread(new TaskProducer(i, queue, tasksPerProducer), "producer-" + i);
                producerThreads.add(t);
                t.start();
            }

            // Ждём завершения всех продюсеров
            for (Thread t : producerThreads) {
                t.join();
            }

            System.out.println("Все продюсеры завершили работу. Отправляем POISON_PILL для консюмеров...
");

            // Отправляем специальные задачи-заглушки для остановки консюмеров
            for (int i = 0; i < consumersCount; i++) {
                queue.put(Task.poisonPill());
            }

            // Ждём завершения всех консюмеров
            for (Thread t : consumerThreads) {
                t.join();
            }

            System.out.println("
=== Демонстрация завершена ===");
        }
    }
