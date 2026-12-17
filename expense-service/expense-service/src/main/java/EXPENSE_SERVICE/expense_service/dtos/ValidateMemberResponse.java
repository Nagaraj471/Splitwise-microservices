package EXPENSE_SERVICE.expense_service.dtos;

import java.util.List;

public record ValidateMemberResponse(
        List<Long> validUserIds
) {
}
