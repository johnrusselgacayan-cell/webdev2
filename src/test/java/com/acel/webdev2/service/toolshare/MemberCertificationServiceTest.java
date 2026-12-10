package com.acel.webdev2.service.toolshare;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.doThrow;

class MemberCertificationServiceTest {

    private static final String INSERT_MEMBER =
            "INSERT INTO member (member_id, name, phone, membership_start_date) VALUES (?, ?, ?, ?)";
    private static final String INSERT_CERTIFICATION =
            "INSERT INTO membercertification (member_id, certification_id, completion_date) VALUES (?, ?, ?)";

    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final MemberCertificationService service = new MemberCertificationService(jdbcTemplate);

    @Test
    void registersMemberBeforeCreatingCertificationLink() {
        LocalDate date = LocalDate.of(2026, 12, 10);

        service.registerMemberWithCertification(601, "Test Member", "555-0601", date, 3, date);

        var ordered = inOrder(jdbcTemplate);
        ordered.verify(jdbcTemplate).update(
                eq(INSERT_MEMBER), eq((Object) 601), eq((Object) "Test Member"),
                eq((Object) "555-0601"), eq((Object) date));
        ordered.verify(jdbcTemplate).update(
                eq(INSERT_CERTIFICATION), eq((Object) 601), eq((Object) 3), eq((Object) date));
        ordered.verifyNoMoreInteractions();
    }

    @Test
    void propagatesCertificationConstraintFailureAfterMemberInsert() {
        LocalDate date = LocalDate.of(2026, 12, 10);
        var failure = new DataIntegrityViolationException("constraint failure");
        doThrow(failure).when(jdbcTemplate).update(
                eq(INSERT_CERTIFICATION), eq((Object) 602), eq((Object) 999999), eq((Object) date));

        DataIntegrityViolationException actual = assertThrows(
                DataIntegrityViolationException.class,
                () -> service.registerMemberWithCertification(
                        602, "Rollback Candidate", "555-0602", date, 999999, date));

        assertSame(failure, actual);
        verify(jdbcTemplate).update(
                eq(INSERT_MEMBER), eq((Object) 602), eq((Object) "Rollback Candidate"),
                eq((Object) "555-0602"), eq((Object) date));
        verify(jdbcTemplate).update(
                eq(INSERT_CERTIFICATION), eq((Object) 602), eq((Object) 999999), eq((Object) date));
        verifyNoMoreInteractions(jdbcTemplate);
    }

    @Test
    void doesNotAttemptCertificationLinkWhenMemberInsertFails() {
        LocalDate date = LocalDate.of(2026, 12, 10);
        var failure = new DataIntegrityViolationException("member insert failure");
        doThrow(failure).when(jdbcTemplate).update(
                eq(INSERT_MEMBER), eq((Object) 603), eq((Object) "Duplicate Candidate"),
                eq((Object) "555-0603"), eq((Object) date));

        DataIntegrityViolationException actual = assertThrows(
                DataIntegrityViolationException.class,
                () -> service.registerMemberWithCertification(
                        603, "Duplicate Candidate", "555-0603", date, 3, date));

        assertSame(failure, actual);
        verify(jdbcTemplate).update(
                eq(INSERT_MEMBER), eq((Object) 603), eq((Object) "Duplicate Candidate"),
                eq((Object) "555-0603"), eq((Object) date));
        verifyNoMoreInteractions(jdbcTemplate);
    }
}
