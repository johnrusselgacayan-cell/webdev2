
package com.acel.webdev2.service;

import com.acel.webdev2.model.Task;
import com.acel.webdev2.repository.TaskRepository;
import com.acel.webdev2.exception.TaskNotFoundException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class TaskService {

    private static final Set<String> SORT_FIELDS = Set.of("id", "title", "completed");
    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> findAll() {
        return taskRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    public Task getById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task save(Task task) {
        return taskRepository.save(task);
    }

    public void delete(Long id) {
        getById(id);
        taskRepository.deleteById(id);
    }

    public Page<Task> findAll(int page, int size,
                              String sort, String direction,
                              Boolean completed) {

        if (!SORT_FIELDS.contains(sort)) {
            throw new IllegalArgumentException("Unsupported task sort field.");
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException("Task sort direction must be asc or desc.");
        }

        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);

        Sort.Direction dir =
            "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(
            safePage, safeSize, Sort.by(dir, sort));

        return completed == null
                ? taskRepository.findAll(pageable)
                : taskRepository.findAllByCompleted(completed, pageable);
    }
}
