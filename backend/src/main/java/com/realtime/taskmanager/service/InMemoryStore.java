package com.realtime.taskmanager.service;

import com.realtime.taskmanager.model.Task;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryStore {
    private static final Map<String, Task> store = new ConcurrentHashMap<>();

    static {
        Task task1 = new Task(UUID.randomUUID().toString(), "Learn React", "Study React hooks and state management", false);
        Task task2 = new Task(UUID.randomUUID().toString(), "Build Spring Boot API", "Create REST endpoints for the app", true);
        Task task3 = new Task(UUID.randomUUID().toString(), "Setup Firebase", "Configure Firebase Realtime Database", false);
        store.put(task1.getId(), task1);
        store.put(task2.getId(), task2);
        store.put(task3.getId(), task3);
    }

    public static List<Task> getTasks() {
        return new java.util.ArrayList<>(store.values());
    }

    public static Task addTask(Task task) {
        store.put(task.getId(), task);
        return task;
    }

    public static Task updateTask(String id, Task task) {
        task.setId(id);
        task.setUpdatedAt(System.currentTimeMillis());
        store.put(id, task);
        return task;
    }

    public static void deleteTask(String id) {
        store.remove(id);
    }
}
