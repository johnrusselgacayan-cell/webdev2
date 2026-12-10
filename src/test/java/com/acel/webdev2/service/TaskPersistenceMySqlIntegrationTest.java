package com.acel.webdev2.service;

import com.acel.webdev2.Week16MySqlTestSupport;
import com.acel.webdev2.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "WEEK16_MYSQL_IT", matches = "true")
class TaskPersistenceMySqlIntegrationTest {

    @DynamicPropertySource
    static void dedicatedMySqlDatabase(DynamicPropertyRegistry registry) {
        Week16MySqlTestSupport.registerProperties(registry);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TaskService taskService;

    @BeforeEach
    void verifyDedicatedDatabaseAndIndependentTransaction() {
        assertEquals("toolshare_week16_test",
                jdbcTemplate.queryForObject("SELECT DATABASE()", String.class));
        assertFalse(TransactionSynchronizationManager.isActualTransactionActive());
    }

    @Test
    void taskIsPersistedAndIncludedInDatabaseFilteredPage() {
        String title = "Week17-" + UUID.randomUUID();
        Task created = taskService.save(new Task(null, title, "release persistence test", false));
        assertNotNull(created.getId());

        try {
            Task reloaded = taskService.getById(created.getId());
            assertEquals(title, reloaded.getTitle());
            assertFalse(reloaded.isCompleted());

            var page = taskService.findAll(0, 100, "id", "asc", false);
            assertTrue(page.getContent().stream()
                    .anyMatch(task -> task.getId().equals(created.getId())));
        } finally {
            taskService.delete(created.getId());
        }
    }
}
