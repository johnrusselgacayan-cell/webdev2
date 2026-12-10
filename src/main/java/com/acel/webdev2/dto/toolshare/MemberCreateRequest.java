package com.acel.webdev2.dto.toolshare;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MemberCreateRequest(
        @NotNull @Positive Integer memberId,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 20) String phone,
        @NotNull LocalDate membershipStartDate
) {
}
