package com.splitwise.balance_service.dtos;

import java.math.BigDecimal;

public record SettlementResponse(
        Long fromUserId,
        Long toUserID,
        BigDecimal amount
) {
}
