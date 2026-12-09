package com.tomasmendez.picadito.club.dto;

import java.math.BigDecimal;

import com.tomasmendez.picadito.club.Sport;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CourtRequest(
        @NotBlank @Size(max = 50) String name,
        @NotNull Sport sport,
        @Size(max = 30) String surface,
        @NotNull Boolean covered,
        @NotNull @Min(15) @Max(240) Integer slotDurationMinutes,
        @NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal basePrice) {
}
