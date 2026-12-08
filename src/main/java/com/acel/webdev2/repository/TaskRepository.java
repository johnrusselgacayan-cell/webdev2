
package com.acel.webdev2.repository;

import com.acel.webdev2.model.Task;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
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

    public Page<Task> findAll(Pageable pageable, Boolean completed) {

        List<Task> filtered = new ArrayList<>(tasks);

        if (completed != null) {
            filtered.removeIf(task -> task.isCompleted() != completed);
        }

        Sort.Order order = pageable.getSort().getOrderFor("title");
        Sort.Order idOrder = pageable.getSort().getOrderFor("id");
        Sort.Order completedOrder = pageable.getSort().getOrderFor("completed");

        Comparator<Task> comparator = Comparator.comparing(Task::getId);

        if (order != null) {
            comparator = Comparator.comparing(
                Task::getTitle, String.CASE_INSENSITIVE_ORDER);
            if (order.isDescending()) comparator = comparator.reversed();
        } else if (completedOrder != null) {
            comparator = Comparator.comparing(Task::isCompleted);
            if (completedOrder.isDescending()) comparator = comparator.reversed();
        } else if (idOrder != null && idOrder.isDescending()) {
            comparator = comparator.reversed();
        }

        filtered.sort(comparator);

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), filtered.size());

        List<Task> content = start >= filtered.size()
                ? List.of()
                : filtered.subList(start, end);

        return new PageImpl<>(content, pageable, filtered.size());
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
            tasks.removeIf(existing ->
                existing.getId().equals(task.getId()));
            tasks.add(task);
        }
        return task;
    }

    public void deleteById(Long id) {
        tasks.removeIf(task -> task.getId().equals(id));
    }
}
