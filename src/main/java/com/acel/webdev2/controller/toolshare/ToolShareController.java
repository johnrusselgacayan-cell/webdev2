
package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.model.toolshare.Member;
import com.acel.webdev2.model.toolshare.Tool;
import com.acel.webdev2.repository.toolshare.MemberRepository;
import com.acel.webdev2.repository.toolshare.ToolRepository;
import com.acel.webdev2.repository.toolshare.BorrowingRepository;
import com.acel.webdev2.repository.toolshare.StorageLocationRepository;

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
    public ResponseEntity<?> createMember(@RequestBody Member member) {
        if (member.getMemberId() == null ||
                blank(member.getName()) ||
                blank(member.getPhone()) ||
                member.getMembershipStartDate() == null) {
            return ResponseEntity.badRequest().body("All member fields are required.");
        }

        if (memberRepository.existsById(member.getMemberId())) {
            return ResponseEntity.status(409).body("Member ID already exists.");
        }

        return ResponseEntity.ok(memberRepository.save(member));
    }

    @PutMapping("/members/{id}")
    public ResponseEntity<?> updateMember(
            @PathVariable Integer id,
            @RequestBody Member input) {

        Member member = memberRepository.findById(id).orElse(null);

        if (member == null) {
            return ResponseEntity.notFound().build();
        }

        if (blank(input.getName()) || blank(input.getPhone())
                || input.getMembershipStartDate() == null) {
            return ResponseEntity.badRequest().body("All member fields are required.");
        }

        member.setName(input.getName());
        member.setPhone(input.getPhone());
        member.setMembershipStartDate(input.getMembershipStartDate());

        return ResponseEntity.ok(memberRepository.save(member));
    }

    @DeleteMapping("/members/{id}")
    public ResponseEntity<?> deleteMember(@PathVariable Integer id) {
        if (!memberRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        boolean inUse = borrowingRepository.findAll().stream()
                .anyMatch(b -> b.getId().getMemberId().equals(id));

        if (inUse) {
            return ResponseEntity.badRequest()
                    .body("Cannot delete member: borrowing records exist.");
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
    public ResponseEntity<?> createTool(@RequestBody Tool tool) {
        if (tool.getToolId() == null ||
                blank(tool.getName()) ||
                blank(tool.getCategory()) ||
                tool.getPurchaseDate() == null ||
                blank(tool.getLocationCode())) {
            return ResponseEntity.badRequest().body("All tool fields are required.");
        }

        if (toolRepository.existsById(tool.getToolId())) {
            return ResponseEntity.status(409).body("Tool ID already exists.");
        }

        if (!locationRepository.existsById(tool.getLocationCode())) {
            return ResponseEntity.badRequest().body("Storage location does not exist.");
        }

        return ResponseEntity.ok(toolRepository.save(tool));
    }

    @PutMapping("/tools/{id}")
    public ResponseEntity<?> updateTool(
            @PathVariable Integer id,
            @RequestBody Tool input) {

        Tool tool = toolRepository.findById(id).orElse(null);

        if (tool == null) {
            return ResponseEntity.notFound().build();
        }

        if (blank(input.getName()) ||
                blank(input.getCategory()) ||
                input.getPurchaseDate() == null ||
                blank(input.getLocationCode())) {
            return ResponseEntity.badRequest().body("All tool fields are required.");
        }

        if (!locationRepository.existsById(input.getLocationCode())) {
            return ResponseEntity.badRequest().body("Storage location does not exist.");
        }

        tool.setName(input.getName());
        tool.setCategory(input.getCategory());
        tool.setPurchaseDate(input.getPurchaseDate());
        tool.setLocationCode(input.getLocationCode());

        return ResponseEntity.ok(toolRepository.save(tool));
    }

    @DeleteMapping("/tools/{id}")
    public ResponseEntity<?> deleteTool(@PathVariable Integer id) {
        if (!toolRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        boolean inUse = borrowingRepository.findAll().stream()
                .anyMatch(b -> b.getId().getToolId().equals(id));

        if (inUse) {
            return ResponseEntity.badRequest()
                    .body("Cannot delete tool: borrowing records exist.");
        }

        toolRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
