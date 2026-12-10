package com.acel.webdev2.dto.toolshare;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ToolCreateRequest(
        @NotNull @Positive Integer toolId,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 50) String category,
        @NotNull LocalDate purchaseDate,
        @NotBlank @Size(max = 20) String locationCode
) {
}
