package com.splitwise.balance_service.controllers;

import com.splitwise.balance_service.clients.ExpenseServiceClient;
import com.splitwise.balance_service.dtos.BalanceResponse;
import com.splitwise.balance_service.dtos.ExpenseResponse;
import com.splitwise.balance_service.dtos.RequestDto;
import com.splitwise.balance_service.dtos.SettlementResponse;
import com.splitwise.balance_service.entities.Settlement;
import com.splitwise.balance_service.services.BalanceService;
import com.splitwise.balance_service.services.SettlementService;
import lombok.AllArgsConstructor;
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

    @GetMapping("groups/{groupId}/settlements")
    public ResponseEntity<List<SettlementResponse>> settleMoney(
            @PathVariable("groupId") Long groupId){
        return ResponseEntity.ok(balanceService.settleMoney(groupId));
    }

    @PostMapping("/groups/{groupId}/settlements")
    public ResponseEntity<Settlement> createSettlement(
            @RequestBody RequestDto requestDto,
            @PathVariable Long groupId
            ){
       Settlement settlement=settlementService.createSettlement(
                groupId,
                requestDto.fromUserId(),
                requestDto.toUserId(),
                requestDto.amount()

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
