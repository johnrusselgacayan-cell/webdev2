package com.acel.webdev2.service;

import com.acel.webdev2.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private final TaskRepository taskRepository = mock(TaskRepository.class);
    private final TaskService taskService = new TaskService(taskRepository);

    @Test
    void appliesBoundedPageSizeAndAllowlistedSort() {
        when(taskRepository.findAll(any(Pageable.class)))
                .thenAnswer(invocation -> Page.empty(invocation.getArgument(0)));

        taskService.findAll(-1, 500, "title", "desc", null);

        verify(taskRepository).findAll(
                PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "title")));
    }

    @Test
    void appliesCompletionFilterAtRepositoryQuery() {
        when(taskRepository.findAllByCompleted(anyBoolean(), any(Pageable.class)))
                .thenAnswer(invocation -> Page.empty(invocation.getArgument(1)));

        taskService.findAll(2, 10, "id", "asc", true);

        verify(taskRepository).findAllByCompleted(
                true, PageRequest.of(2, 10, Sort.by("id")));
    }

    @Test
    void rejectsUnrecognizedSortWithoutQueryingRepository() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.findAll(0, 20, "password", "asc", null));

        assertEquals("Unsupported task sort field.", exception.getMessage());
        verify(taskRepository, never()).findAll(any(Pageable.class));
    }
}
