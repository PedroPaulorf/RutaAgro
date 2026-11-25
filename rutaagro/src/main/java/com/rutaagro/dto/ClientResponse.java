package com.rutaagro.dto;

import java.util.UUID;

public record ClientResponse(
        UUID id,
        String name,
        String phone,
        String cpf) {
}
