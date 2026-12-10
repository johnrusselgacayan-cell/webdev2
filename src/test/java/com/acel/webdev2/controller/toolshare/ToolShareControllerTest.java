package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.dto.toolshare.MemberCreateRequest;
import com.acel.webdev2.dto.toolshare.MemberUpdateRequest;
import com.acel.webdev2.dto.toolshare.ToolCreateRequest;
import com.acel.webdev2.dto.toolshare.ToolUpdateRequest;
import com.acel.webdev2.model.toolshare.Borrowing;
import com.acel.webdev2.model.toolshare.BorrowingId;
import com.acel.webdev2.model.toolshare.Member;
import com.acel.webdev2.model.toolshare.Tool;
import com.acel.webdev2.repository.toolshare.BorrowingRepository;
import com.acel.webdev2.repository.toolshare.MemberRepository;
import com.acel.webdev2.repository.toolshare.StorageLocationRepository;
import com.acel.webdev2.repository.toolshare.ToolRepository;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ToolShareControllerTest {

    private final MemberRepository members = mock(MemberRepository.class);
    private final ToolRepository tools = mock(ToolRepository.class);
    private final BorrowingRepository borrowings = mock(BorrowingRepository.class);
    private final StorageLocationRepository locations = mock(StorageLocationRepository.class);
    private final ToolShareController controller =
            new ToolShareController(members, tools, borrowings, locations);

    @Test
    void createsMemberWithCreatedStatus() {
        when(members.existsById(101)).thenReturn(false);
        when(members.save(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.createMember(new MemberCreateRequest(
                101, "Ada Member", "555-0101", LocalDate.of(2026, 12, 1)));

        assertEquals(201, response.getStatusCode().value());
        assertEquals(101, ((Member) response.getBody()).getMemberId());
    }

    @Test
    void rejectsInvalidMemberFieldsWithBeanValidation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var violations = factory.getValidator().validate(
                    new MemberCreateRequest(0, " ", "123456789012345678901", null));

            assertTrue(violations.stream().anyMatch(error -> error.getPropertyPath().toString().equals("memberId")));
            assertTrue(violations.stream().anyMatch(error -> error.getPropertyPath().toString().equals("name")));
            assertTrue(violations.stream().anyMatch(error -> error.getPropertyPath().toString().equals("phone")));
            assertTrue(violations.stream().anyMatch(error -> error.getPropertyPath().toString().equals("membershipStartDate")));
        }
    }

    @Test
    void returnsConflictForDuplicateMemberId() {
        when(members.existsById(105)).thenReturn(true);

        var response = controller.createMember(new MemberCreateRequest(
                105, "Duplicate", "555-0105", LocalDate.of(2026, 12, 5)));

        assertEquals(409, response.getStatusCode().value());
        verify(members, never()).save(any(Member.class));
    }

    @Test
    void updatesMemberWithCompleteMutableRepresentation() {
        Member existing = member(102);
        when(members.findById(102)).thenReturn(Optional.of(existing));
        when(members.save(existing)).thenReturn(existing);

        var response = controller.updateMember(
                102, new MemberUpdateRequest("Updated", "555-0102", LocalDate.of(2026, 12, 2)));

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Updated", existing.getName());
        assertEquals("555-0102", existing.getPhone());
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingMember() {
        when(members.findById(404)).thenReturn(Optional.empty());

        var response = controller.updateMember(
                404, new MemberUpdateRequest("Name", "555-0104", LocalDate.of(2026, 12, 4)));

        assertEquals(404, response.getStatusCode().value());
        verify(members, never()).save(any(Member.class));
    }

    @Test
    void refusesToDeleteMemberReferencedByBorrowing() {
        when(members.existsById(103)).thenReturn(true);
        when(borrowings.findAll()).thenReturn(List.of(
                new Borrowing(new BorrowingId(103, 1, LocalDate.of(2026, 12, 3)), null)));

        var response = controller.deleteMember(103);

        assertEquals(409, response.getStatusCode().value());
        verify(members, never()).deleteById(103);
    }

    @Test
    void returnsNotFoundWhenDeletingMissingMember() {
        when(members.existsById(404)).thenReturn(false);

        var response = controller.deleteMember(404);

        assertEquals(404, response.getStatusCode().value());
        verify(members, never()).deleteById(404);
    }

    @Test
    void returnsNoContentWhenDeletingUnreferencedMember() {
        when(members.existsById(106)).thenReturn(true);
        when(borrowings.findAll()).thenReturn(List.of());

        var response = controller.deleteMember(106);

        assertEquals(204, response.getStatusCode().value());
        verify(members).deleteById(106);
    }

    @Test
    void createsToolOnlyWithExistingLocation() {
        when(tools.existsById(201)).thenReturn(false);
        when(locations.existsById("LOCKER-A")).thenReturn(true);
        when(tools.save(any(Tool.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.createTool(new ToolCreateRequest(
                201, "Drill", "Power", LocalDate.of(2026, 12, 1), "LOCKER-A"));

        assertEquals(201, response.getStatusCode().value());
        assertEquals(201, ((Tool) response.getBody()).getToolId());
    }

    @Test
    void rejectsToolWithUnknownLocation() {
        when(tools.existsById(202)).thenReturn(false);
        when(locations.existsById("MISSING")).thenReturn(false);

        var response = controller.createTool(new ToolCreateRequest(
                202, "Saw", "Hand", LocalDate.of(2026, 12, 1), "MISSING"));

        assertEquals(400, response.getStatusCode().value());
        verify(tools, never()).save(any(Tool.class));
    }

    @Test
    void returnsConflictForDuplicateToolId() {
        when(tools.existsById(205)).thenReturn(true);

        var response = controller.createTool(new ToolCreateRequest(
                205, "Duplicate", "Power", LocalDate.of(2026, 12, 5), "LOCKER-A"));

        assertEquals(409, response.getStatusCode().value());
        verify(tools, never()).save(any(Tool.class));
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingTool() {
        when(tools.findById(404)).thenReturn(Optional.empty());

        var response = controller.updateTool(
                404, new ToolUpdateRequest("Name", "Category",
                        LocalDate.of(2026, 12, 4), "LOCKER-A"));

        assertEquals(404, response.getStatusCode().value());
        verify(tools, never()).save(any(Tool.class));
    }

    @Test
    void updatesToolWithCompleteMutableRepresentation() {
        Tool existing = tool(206);
        when(tools.findById(206)).thenReturn(Optional.of(existing));
        when(locations.existsById("LOCKER-B")).thenReturn(true);
        when(tools.save(existing)).thenReturn(existing);

        var response = controller.updateTool(
                206, new ToolUpdateRequest("Updated drill", "Power",
                        LocalDate.of(2026, 12, 6), "LOCKER-B"));

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Updated drill", existing.getName());
        assertEquals("LOCKER-B", existing.getLocationCode());
    }

    @Test
    void returnsNoContentWhenDeletingUnreferencedTool() {
        when(tools.existsById(203)).thenReturn(true);
        when(borrowings.findAll()).thenReturn(List.of());

        var response = controller.deleteTool(203);

        assertEquals(204, response.getStatusCode().value());
        verify(tools).deleteById(203);
    }

    @Test
    void refusesToDeleteToolReferencedByBorrowing() {
        when(tools.existsById(204)).thenReturn(true);
        when(borrowings.findAll()).thenReturn(List.of(
                new Borrowing(new BorrowingId(1, 204, LocalDate.of(2026, 12, 4)), null)));

        var response = controller.deleteTool(204);

        assertEquals(409, response.getStatusCode().value());
        verify(tools, never()).deleteById(204);
    }

    @Test
    void documentsTheWorkflowServiceTransactionBoundary() throws NoSuchMethodException {
        var method = com.acel.webdev2.service.toolshare.MemberCertificationService.class
                .getMethod("registerMemberWithCertification",
                        Integer.class, String.class, String.class, LocalDate.class,
                        Integer.class, LocalDate.class);

        assertNotNull(method.getAnnotation(org.springframework.transaction.annotation.Transactional.class));
    }

    private Member member(Integer id) {
        Member member = new Member();
        member.setMemberId(id);
        member.setName("Original");
        member.setPhone("555-0000");
        member.setMembershipStartDate(LocalDate.of(2026, 1, 1));
        return member;
    }

    private Tool tool(Integer id) {
        Tool tool = new Tool();
        tool.setToolId(id);
        tool.setName("Original tool");
        tool.setCategory("Hand");
        tool.setPurchaseDate(LocalDate.of(2026, 1, 1));
        tool.setLocationCode("LOCKER-A");
        return tool;
    }
}
