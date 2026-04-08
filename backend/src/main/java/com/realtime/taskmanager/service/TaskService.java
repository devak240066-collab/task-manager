package com.realtime.taskmanager.service;

import com.google.api.core.ApiFuture;
import com.google.firebase.database.*;
import com.realtime.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@Service
public class TaskService {

    private final DatabaseReference databaseRef;
    private static final String TASKS_PATH = "tasks";

    public TaskService() {
        try {
            FirebaseDatabase db = FirebaseDatabase.getInstance();
            databaseRef = db.getReference(TASKS_PATH);
            System.out.println("Firebase Database connected!");
        } catch (Exception e) {
            System.out.println("Firebase not available, using in-memory store");
            this.databaseRef = null;
        }
    }

    public List<Task> getAllTasks() {
        if (databaseRef == null) {
            return InMemoryStore.getTasks();
        }

        List<Task> tasks = new ArrayList<>();
        try {
            DataSnapshot snapshot = databaseRef.get().get();
            for (DataSnapshot child : snapshot.getChildren()) {
                Task task = child.getValue(Task.class);
                if (task != null) {
                    task.setId(child.getKey());
                    tasks.add(task);
                }
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public Task createTask(Task task) {
        if (databaseRef == null) {
            return InMemoryStore.addTask(task);
        }

        String id = UUID.randomUUID().toString();
        task.setId(id);
        task.setCreatedAt(System.currentTimeMillis());
        task.setUpdatedAt(System.currentTimeMillis());

        databaseRef.child(id).setValueAsync(task);
        return task;
    }

    public Task updateTask(String id, Task task) {
        if (databaseRef == null) {
            return InMemoryStore.updateTask(id, task);
        }

        task.setId(id);
        task.setUpdatedAt(System.currentTimeMillis());
        databaseRef.child(id).updateChildrenAsync(taskToMap(task));
        return task;
    }

    public void deleteTask(String id) {
        if (databaseRef == null) {
            InMemoryStore.deleteTask(id);
            return;
        }
        databaseRef.child(id).removeValueAsync();
    }

    private DatabaseReference.DatabaseReferenceListener __doNothingListener = new DatabaseReference.DatabaseReferenceListener() {
        @Override
        public void onDataChange(DataSnapshot snapshot) {}

        @Override
        public void onCancelled(DatabaseError error) {}
    };

    private DatabaseReference.CompletionListener __doNothingCompletionListener = new DatabaseReference.CompletionListener() {
        @Override
        public void onComplete(DatabaseError error, DatabaseReference ref) {}
    };

    private java.util.Map<String, Object> taskToMap(Task task) {
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("title", task.getTitle());
        map.put("description", task.getDescription());
        map.put("completed", task.isCompleted());
        map.put("updatedAt", task.getUpdatedAt());
        return map;
    }
}
