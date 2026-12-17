package com.splitwise.balance_service.dtos;

import java.math.BigDecimal;

public record RequestDto(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount
) {
}
