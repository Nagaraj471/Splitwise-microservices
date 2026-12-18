package com.splitwise.balance_service.controllers;

import com.splitwise.balance_service.clients.ExpenseServiceClient;
import com.splitwise.balance_service.dtos.*;
import com.splitwise.balance_service.entities.Settlement;
import com.splitwise.balance_service.services.BalanceService;
import com.splitwise.balance_service.services.SettlementService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/balances")
@AllArgsConstructor
public class BalanceController {
    private final ExpenseServiceClient expenseServiceClient;
    private final BalanceService balanceService;
    private final SettlementService settlementService;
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

    @GetMapping("/groups/{groupId}/settlement-suggestions")
    public ResponseEntity<List<SettlementSuggestionResponse>> settleMoney(
            @PathVariable Long groupId) {

        return ResponseEntity.ok(balanceService.settleMoney(groupId));
    }

    @PostMapping("/groups/{groupId}/settlements")
    public ResponseEntity<Settlement> createSettlement(
            @PathVariable Long groupId,
            @RequestHeader("X-User-Id") Long requesterId,
            @RequestBody CreateSettlementRequest request
    ) {
        Settlement settlement = settlementService.createSettlement(
                groupId,
                requesterId,
                request.toUserId(),
                request.amount()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(settlement);
    }


    @PatchMapping("/groups/{groupId}/settlements/{settlementId}/complete")
    public ResponseEntity<Settlement> completeSettlement(
            @PathVariable Long settlementId,
            @PathVariable Long groupId,
            @RequestHeader("X-User-Id") Long requesterId
    ){
        Settlement settlement = settlementService.completeSettlement(
                settlementId,
                groupId,
                requesterId
        );

        return ResponseEntity.ok(settlement);
    }
    @PatchMapping("/groups/{groupId}/settlements/{settlementId}/reject")
    public ResponseEntity<Settlement> rejectSettlement(
            @PathVariable Long settlementId,
            @PathVariable Long groupId,
            @RequestHeader("X-User-Id") Long requesterId
    ){
        Settlement settlement = settlementService.rejectSettlement(
                settlementId,
                groupId,
                requesterId
        );

        return ResponseEntity.ok(settlement);
    }



}
