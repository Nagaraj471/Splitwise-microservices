package com.splitwise.balance_service.dtos;

import java.math.BigDecimal;

public record BalanceResponse(
        Long groupId,
        Long userId,
        BigDecimal netBalance
) {
}
