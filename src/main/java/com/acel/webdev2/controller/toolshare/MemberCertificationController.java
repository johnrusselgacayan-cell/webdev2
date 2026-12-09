package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.service.toolshare.MemberCertificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/toolshare")
public class MemberCertificationController {

    private final MemberCertificationService service;

    public MemberCertificationController(MemberCertificationService service) {
        this.service = service;
    }

    @PostMapping("/register-member-certification")
    public ResponseEntity<String> register(
            @RequestBody RegistrationRequest request) {

        service.registerMemberWithCertification(
                request.memberId(),
                request.name(),
                request.phone(),
                request.membershipStartDate(),
                request.certificationId(),
                request.completionDate()
        );

        return ResponseEntity.ok("Member and certification registered successfully.");
    }

    public record RegistrationRequest(
            Integer memberId,
            String name,
            String phone,
            LocalDate membershipStartDate,
            Integer certificationId,
            LocalDate completionDate
    ) {}
}
