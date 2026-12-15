package com.delivery.store.presentation.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record StoreQuoteRequestV1(
        @NotEmpty @Size(max = 50)
        List<@NotNull UUID> menuIds
) {
}
