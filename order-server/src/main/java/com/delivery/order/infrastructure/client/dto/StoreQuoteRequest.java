package com.delivery.order.infrastructure.client.dto;

import java.util.List;
import java.util.UUID;

public record StoreQuoteRequest(List<UUID> menuIds) {
}
