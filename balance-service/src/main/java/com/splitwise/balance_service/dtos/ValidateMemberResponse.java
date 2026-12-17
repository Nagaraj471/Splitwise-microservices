package com.splitwise.balance_service.dtos;

import java.util.List;

public record ValidateMemberResponse(
        List<Long> validUserIds
) {
}
