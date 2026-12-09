
package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.model.toolshare.Member;
import com.acel.webdev2.model.toolshare.Tool;
import com.acel.webdev2.repository.toolshare.MemberRepository;
import com.acel.webdev2.repository.toolshare.ToolRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/toolshare")
public class ToolShareController {

    private final MemberRepository memberRepository;
    private final ToolRepository toolRepository;

    public ToolShareController(
            MemberRepository memberRepository,
            ToolRepository toolRepository) {
        this.memberRepository = memberRepository;
        this.toolRepository = toolRepository;
    }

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
}
