package com.acel.webdev2.repository;

import com.acel.webdev2.model.Task;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepository {

    private final List<Task> tasks = new ArrayList<>();
    private Long nextId = 1L;

    public TaskRepository() {
        save(new Task(null, "Study Java", "Review OOP fundamentals", false));
        save(new Task(null, "Complete WebDev2", "Finish the Task Tracker lab exam", false));
        save(new Task(null, "Read Notes", "Review Spring Boot lessons", true));
    }

    public List<Task> findAll() {
        return tasks;
    }

    public Optional<Task> findById(Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst();
    }

    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(nextId++);
            tasks.add(task);
        } else {
            tasks.removeIf(existing -> existing.getId().equals(task.getId()));
            tasks.add(task);
        }

        return task;
    }
}