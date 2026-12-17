package com.splitwise.balance_service.dtos;

import java.util.List;

public record ValidateGroupResponse(
        List<Long> validUserIds
) {
}
