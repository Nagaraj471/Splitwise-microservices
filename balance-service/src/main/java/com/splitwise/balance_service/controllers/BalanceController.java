package com.splitwise.balance_service.controllers;

import com.splitwise.balance_service.clients.ExpenseServiceClient;
import com.splitwise.balance_service.dtos.BalanceResponse;
import com.splitwise.balance_service.dtos.ExpenseResponse;
import com.splitwise.balance_service.dtos.SettlementResponse;
import com.splitwise.balance_service.services.BalanceService;
import jakarta.ws.rs.OPTIONS;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/balances")
@AllArgsConstructor
public class BalanceController {
    private final ExpenseServiceClient expenseServiceClient;
    private final BalanceService balanceService;
    @GetMapping("/groups/{groupId}")
    public ResponseEntity<List<ExpenseResponse>> getExpenseGroupId(
            @PathVariable("groupId") Long groupId){
        return ResponseEntity.ok(expenseServiceClient.getExpenseByGroupId(groupId));
    }

        @GetMapping("/{groupId}")
        public ResponseEntity<HashMap<Long , BigDecimal>> getBalance(
                @PathVariable("groupId") Long groupId){
            return ResponseEntity.ok(balanceService.getBalance(groupId));
        }

        @GetMapping("/groups/{groupId}/users/{userId}")
        public ResponseEntity<BalanceResponse> getBalanceOfUser(
                @PathVariable("groupId") Long groupId,
                @PathVariable("userId") Long userId){
        return ResponseEntity.ok(balanceService.getBalanceOfUser(userId,groupId));
    }

    @GetMapping("groups/{groupId}/settlements")
    public ResponseEntity<List<SettlementResponse>> settleMoney(
            @PathVariable("groupId") Long groupId){
        return ResponseEntity.ok(balanceService.settleMoney(groupId));
    }
}
