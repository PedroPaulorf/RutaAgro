package com.rutaagro.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateClientRequest(
        @NotBlank(message = "The name is mandatory") @Size(max = 255, message = "The name must have up to 255 characters") String name,
        @NotBlank(message = "The phone is mandatory") @Size(max = 20, message = "The phone must have up to 20 characters") String phone,
        @NotBlank(message = "The CPF is mandatory") @Pattern(regexp = "\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}", message = "The CPF must have 11 digits") String cpf) {
}
