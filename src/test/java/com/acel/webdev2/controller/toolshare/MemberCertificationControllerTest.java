package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.exception.GlobalExceptionHandler;
import com.acel.webdev2.service.toolshare.MemberCertificationService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MemberCertificationControllerTest {

    private final MemberCertificationService service = mock(MemberCertificationService.class);
    private final MemberCertificationController controller =
            new MemberCertificationController(service);

    @Test
    void registersMemberAndCertificationThroughOneWorkflowCall() {
        var request = new MemberCertificationController.RegistrationRequest(
                301, "Workflow Member", "555-0301",
                LocalDate.of(2026, 12, 10), 3, LocalDate.of(2026, 12, 10));

        var response = controller.register(request);

        assertEquals(201, response.getStatusCode().value());
        verify(service).registerMemberWithCertification(
                301, "Workflow Member", "555-0301",
                LocalDate.of(2026, 12, 10), 3, LocalDate.of(2026, 12, 10));
    }

    @Test
    void propagatesWorkflowFailureForSafeConflictHandling() {
        var request = new MemberCertificationController.RegistrationRequest(
                302, "Rollback Member", "555-0302",
                LocalDate.of(2026, 12, 10), 999999, LocalDate.of(2026, 12, 10));
        var failure = new DataIntegrityViolationException("foreign key failure");
        doThrow(failure).when(service).registerMemberWithCertification(
                302, "Rollback Member", "555-0302",
                LocalDate.of(2026, 12, 10), 999999, LocalDate.of(2026, 12, 10));

        var propagated = assertThrows(
                DataIntegrityViolationException.class,
                () -> controller.register(request));
        var error = new GlobalExceptionHandler().handleConflict(propagated);

        assertEquals(409, error.getStatusCode().value());
    }
}
