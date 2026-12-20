package EXPENSE_SERVICE.expense_service.services;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseActivityResponse;
import EXPENSE_SERVICE.expense_service.dtos.ValidateGroupRequest;
import EXPENSE_SERVICE.expense_service.dtos.ValidateGroupResponse;
import EXPENSE_SERVICE.expense_service.entities.Expense;
import EXPENSE_SERVICE.expense_service.exceptions.AccessDeniedException;
import EXPENSE_SERVICE.expense_service.exceptions.ResourceNotFoundException;
import EXPENSE_SERVICE.expense_service.repos.ExpenseActivityRepo;
import EXPENSE_SERVICE.expense_service.repos.ExpenseRepo;
import EXPENSE_SERVICE.expense_service.clients.GroupServiceClient;

import lombok.AllArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ExpenseActivityService {

    private final ExpenseActivityRepo expenseActivityRepo;
    private final ExpenseRepo expenseRepo;
    private final GroupServiceClient groupServiceClient;

    public Page<ExpenseActivityResponse> getAllActivities(
            Long expenseId,
            Long userId,
            Pageable pageable
    ) {

        Expense expense = expenseRepo.findById(expenseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Expense not found"));

        ValidateGroupResponse response =
                groupServiceClient.validateMembers(
                        expense.getGroupId(),
                        new ValidateGroupRequest(List.of(userId))
                );

        if (response == null ||
                response.validUserIds() == null ||
                !response.validUserIds().contains(userId)) {

           throw new AccessDeniedException("You are not member of this group");
        }

        return expenseActivityRepo
                .findByExpenseIdOrderByCreatedAtAsc(expenseId, pageable)
                .map(activity -> new ExpenseActivityResponse(
                        activity.getId(),
                        activity.getExpenseId(),
                        activity.getUserId(),
                        activity.getExpenseActivityAction(),
                        activity.getDetails(),
                        activity.getCreatedAt()
                ));
    }
}