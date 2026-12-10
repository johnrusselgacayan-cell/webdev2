package com.acel.webdev2.service.toolshare;

import com.acel.webdev2.Week16MySqlTestSupport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "WEEK16_MYSQL_IT", matches = "true")
class MemberCertificationMySqlIntegrationTest {

    private static final int FIRST_TEST_MEMBER_ID = 700_000_000;
    private static final int MEMBER_ID_RANGE = 100_000_000;
    private static final LocalDate TEST_DATE = LocalDate.of(2026, 12, 10);

    @DynamicPropertySource
    static void dedicatedMySqlDatabase(DynamicPropertyRegistry registry) {
        Week16MySqlTestSupport.registerProperties(registry);
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MemberCertificationService service;

    private Integer testMemberId;

    @BeforeEach
    void verifyDedicatedDatabaseAndTransactionBoundary() {
        String database = jdbcTemplate.queryForObject("SELECT DATABASE()", String.class);
        assertEquals("toolshare_week16_test", database);
        assertFalse(TransactionSynchronizationManager.isActualTransactionActive(),
                "The integration test must not wrap the service call in a test transaction.");
        testMemberId = unusedMemberId();
    }

    @AfterEach
    void removeOnlyThisTestMember() {
        if (testMemberId != null) {
            jdbcTemplate.update("DELETE FROM membercertification WHERE member_id = ?", testMemberId);
            jdbcTemplate.update("DELETE FROM member WHERE member_id = ?", testMemberId);
        }
    }

    @Test
    void commitsMemberAndCertificationLinkAfterServiceTransactionReturns() {
        int certificationId = jdbcTemplate.queryForObject(
                "SELECT certification_id FROM certification ORDER BY certification_id LIMIT 1",
                Integer.class);
        assertTrue(certificationId > 0, "The disposable test database needs a seeded certification.");

        service.registerMemberWithCertification(
                testMemberId, "Week16 Commit Test", "555-0701", TEST_DATE,
                certificationId, TEST_DATE);

        assertEquals(1, count("SELECT COUNT(*) FROM member WHERE member_id = ?", testMemberId));
        assertEquals(1, count(
                "SELECT COUNT(*) FROM membercertification WHERE member_id = ? AND certification_id = ?",
                testMemberId, certificationId));
    }

    @Test
    void rollsBackMemberWhenCertificationForeignKeyFailsAfterFirstWrite() {
        Integer missingCertificationId = unusedCertificationId();
        assertEquals(0, count(
                "SELECT COUNT(*) FROM certification WHERE certification_id = ?", missingCertificationId));

        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
                () -> service.registerMemberWithCertification(
                        testMemberId, "Week16 Rollback Test", "555-0702", TEST_DATE,
                        missingCertificationId, TEST_DATE));

        assertEquals(0, count("SELECT COUNT(*) FROM member WHERE member_id = ?", testMemberId));
        assertEquals(0, count(
                "SELECT COUNT(*) FROM membercertification WHERE member_id = ?", testMemberId));
    }

    private Integer count(String sql, Object... args) {
        return jdbcTemplate.queryForObject(sql, Integer.class, args);
    }

    private Integer unusedMemberId() {
        for (int attempt = 0; attempt < 20; attempt++) {
            int candidate = FIRST_TEST_MEMBER_ID + ThreadLocalRandom.current().nextInt(MEMBER_ID_RANGE);
            if (count("SELECT COUNT(*) FROM member WHERE member_id = ?", candidate) == 0) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not allocate a unique test member ID.");
    }

    private Integer unusedCertificationId() {
        for (int attempt = 0; attempt < 20; attempt++) {
            int candidate = ThreadLocalRandom.current().nextInt(1_000_000_000, Integer.MAX_VALUE);
            if (count("SELECT COUNT(*) FROM certification WHERE certification_id = ?", candidate) == 0) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not allocate a missing certification ID.");
    }
}
