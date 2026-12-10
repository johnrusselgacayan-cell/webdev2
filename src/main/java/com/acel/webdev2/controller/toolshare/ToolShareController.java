
package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.dto.ErrorResponse;
import com.acel.webdev2.dto.toolshare.MemberCreateRequest;
import com.acel.webdev2.dto.toolshare.MemberUpdateRequest;
import com.acel.webdev2.dto.toolshare.ToolCreateRequest;
import com.acel.webdev2.dto.toolshare.ToolUpdateRequest;
import com.acel.webdev2.model.toolshare.Member;
import com.acel.webdev2.model.toolshare.Tool;
import com.acel.webdev2.repository.toolshare.MemberRepository;
import com.acel.webdev2.repository.toolshare.ToolRepository;
import com.acel.webdev2.repository.toolshare.BorrowingRepository;
import com.acel.webdev2.repository.toolshare.StorageLocationRepository;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/toolshare")
public class ToolShareController {

    private final MemberRepository memberRepository;
    private final ToolRepository toolRepository;
    private final BorrowingRepository borrowingRepository;
    private final StorageLocationRepository locationRepository;

    public ToolShareController(
            MemberRepository memberRepository,
            ToolRepository toolRepository,
            BorrowingRepository borrowingRepository,
            StorageLocationRepository locationRepository) {
        this.memberRepository = memberRepository;
        this.toolRepository = toolRepository;
        this.borrowingRepository = borrowingRepository;
        this.locationRepository = locationRepository;
    }

    // MEMBER CRUD

    @GetMapping("/members")
    public List<Member> getMembers() {
        return memberRepository.findAll();
    }

    @GetMapping("/members/{id}")
    public ResponseEntity<Member> getMember(@PathVariable Integer id) {
        return memberRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/members")
    public ResponseEntity<?> createMember(@Valid @RequestBody MemberCreateRequest request) {
        if (memberRepository.existsById(request.memberId())) {
            return error(HttpStatus.CONFLICT, "Member ID already exists.");
        }

        Member member = new Member();
        member.setMemberId(request.memberId());
        member.setName(request.name().trim());
        member.setPhone(request.phone().trim());
        member.setMembershipStartDate(request.membershipStartDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(memberRepository.save(member));
    }

    @PutMapping("/members/{id}")
    public ResponseEntity<?> updateMember(
            @PathVariable Integer id,
            @Valid @RequestBody MemberUpdateRequest input) {

        Member member = memberRepository.findById(id).orElse(null);
        if (member == null) return error(HttpStatus.NOT_FOUND, "Member not found.");

        member.setName(input.name().trim());
        member.setPhone(input.phone().trim());
        member.setMembershipStartDate(input.membershipStartDate());

        return ResponseEntity.ok(memberRepository.save(member));
    }

    @DeleteMapping("/members/{id}")
    public ResponseEntity<?> deleteMember(@PathVariable Integer id) {
        if (!memberRepository.existsById(id)) {
            return error(HttpStatus.NOT_FOUND, "Member not found.");
        }

        boolean inUse = borrowingRepository.findAll().stream()
                .anyMatch(b -> b.getId().getMemberId().equals(id));

        if (inUse) {
            return error(HttpStatus.CONFLICT,
                    "Cannot delete member: borrowing records exist.");
        }

        memberRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // TOOL CRUD

    @GetMapping("/tools")
    public List<Tool> getTools() {
        return toolRepository.findAll();
    }

    @GetMapping("/tools/{id}")
    public ResponseEntity<Tool> getTool(@PathVariable Integer id) {
        return toolRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/tools")
    public ResponseEntity<?> createTool(@Valid @RequestBody ToolCreateRequest request) {
        if (toolRepository.existsById(request.toolId())) {
            return error(HttpStatus.CONFLICT, "Tool ID already exists.");
        }

        if (!locationRepository.existsById(request.locationCode())) {
            return error(HttpStatus.BAD_REQUEST, "Storage location does not exist.");
        }

        Tool tool = new Tool();
        tool.setToolId(request.toolId());
        tool.setName(request.name().trim());
        tool.setCategory(request.category().trim());
        tool.setPurchaseDate(request.purchaseDate());
        tool.setLocationCode(request.locationCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(toolRepository.save(tool));
    }

    @PutMapping("/tools/{id}")
    public ResponseEntity<?> updateTool(
            @PathVariable Integer id,
            @Valid @RequestBody ToolUpdateRequest input) {

        Tool tool = toolRepository.findById(id).orElse(null);

        if (tool == null) {
            return error(HttpStatus.NOT_FOUND, "Tool not found.");
        }

        if (!locationRepository.existsById(input.locationCode())) {
            return error(HttpStatus.BAD_REQUEST, "Storage location does not exist.");
        }

        tool.setName(input.name().trim());
        tool.setCategory(input.category().trim());
        tool.setPurchaseDate(input.purchaseDate());
        tool.setLocationCode(input.locationCode());

        return ResponseEntity.ok(toolRepository.save(tool));
    }

    @DeleteMapping("/tools/{id}")
    public ResponseEntity<?> deleteTool(@PathVariable Integer id) {
        if (!toolRepository.existsById(id)) {
            return error(HttpStatus.NOT_FOUND, "Tool not found.");
        }

        boolean inUse = borrowingRepository.findAll().stream()
                .anyMatch(b -> b.getId().getToolId().equals(id));

        if (inUse) {
            return error(HttpStatus.CONFLICT,
                    "Cannot delete tool: borrowing records exist.");
        }

        toolRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), message, null));
    }
}
