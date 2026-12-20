package EXPENSE_SERVICE.expense_service.controller;

import EXPENSE_SERVICE.expense_service.dtos.ExpenseActivityResponse;
import EXPENSE_SERVICE.expense_service.services.ExpenseActivityService;

import lombok.AllArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/history")
@AllArgsConstructor
public class ExpenseActivityController {

    private final ExpenseActivityService expenseActivityService;

    @GetMapping("/{expenseId}")
    public ResponseEntity<Page<ExpenseActivityResponse>> getAllActivities(
            @PathVariable Long expenseId,
            @RequestHeader("X-User-Id") Long userId,
            Pageable pageable
    ) {

        return ResponseEntity.ok(
                expenseActivityService.getAllActivities(
                        expenseId, userId, pageable
                )
        );
    }
}