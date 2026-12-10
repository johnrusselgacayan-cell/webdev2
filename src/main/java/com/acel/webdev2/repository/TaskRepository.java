package com.acel.webdev2.repository;

import com.acel.webdev2.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findAllByCompleted(boolean completed, Pageable pageable);
}
