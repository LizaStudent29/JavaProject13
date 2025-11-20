package org.example.blockingqueuepc;

import java.time.Instant;
import java.util.UUID;

/**
 * Модель задачи, которая передаётся между Producer и Consumer через BlockingQueue.
 * В примере задача имитирует URL, который нужно обработать (спарсить и т.п.).
 */
public class Task {

    private final String id;
    private final String payload;
    private final Instant createdAt;
    private final boolean poisonPill;

    private Task(String id, String payload, Instant createdAt, boolean poisonPill) {
        this.id = id;
        this.payload = payload;
        this.createdAt = createdAt;
        this.poisonPill = poisonPill;
    }

    /**
     * Создание «обычной» задачи.
     */
    public static Task regular(String payload) {
        return new Task(UUID.randomUUID().toString(), payload, Instant.now(), false);
    }

    /**
     * Создание специальной задачи-заглушки (poison pill) для остановки потребителей.
     */
    public static Task poisonPill() {
        return new Task("POISON", "POISON", Instant.now(), true);
    }

    public String getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isPoisonPill() {
        return poisonPill;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id='" + id + '\'' +
                ", payload='" + payload + '\'' +
                ", createdAt=" + createdAt +
                ", poisonPill=" + poisonPill +
                '}';
    }
}
