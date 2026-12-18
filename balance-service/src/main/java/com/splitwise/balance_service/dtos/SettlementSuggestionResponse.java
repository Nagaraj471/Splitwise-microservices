package com.splitwise.balance_service.dtos;

import java.math.BigDecimal;

public record SettlementSuggestionResponse(

        Long fromUserId,
        Long toUserId,
        BigDecimal amount

) {
}
