package com.splitwise.balance_service.dtos;

import com.splitwise.balance_service.enums.Status;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SettlementResponse(
        Long id,
        Long groupId,
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        Status status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
