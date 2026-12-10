package com.acel.webdev2.controller.toolshare;

import com.acel.webdev2.service.toolshare.MemberCertificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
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
            @Valid @RequestBody RegistrationRequest request) {

        service.registerMemberWithCertification(
                request.memberId(),
                request.name(),
                request.phone(),
                request.membershipStartDate(),
                request.certificationId(),
                request.completionDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Member and certification registered successfully.");
    }

    public record RegistrationRequest(
            @NotNull @Positive Integer memberId,
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 20) String phone,
            @NotNull LocalDate membershipStartDate,
            @NotNull @Positive Integer certificationId,
            @NotNull LocalDate completionDate
    ) {}
}
