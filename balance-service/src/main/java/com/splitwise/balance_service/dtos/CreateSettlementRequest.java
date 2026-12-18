package com.splitwise.balance_service.dtos;

import java.math.BigDecimal;

public record CreateSettlementRequest(
        Long toUserId,
        BigDecimal amount
) {
}
