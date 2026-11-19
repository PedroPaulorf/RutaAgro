package com.rutaagro.dto;

import com.rutaagro.enums.OperationalStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTractorRequest(
        @NotBlank(message = "The model is mandatory") @Size(max = 255, message = "The model must have up to 255 characters") String model,
        @NotNull(message = "The operational status is mandatory") OperationalStatus operationalStatus) {
}
