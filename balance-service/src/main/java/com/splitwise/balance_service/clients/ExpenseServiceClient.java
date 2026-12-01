package com.splitwise.balance_service.clients;

import com.splitwise.balance_service.dtos.ExpenseResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "EXPENSE-SERVICE")
public interface ExpenseServiceClient {
    @GetMapping("expenses/groups/{groupId}")
    public List<ExpenseResponse> getExpenseByGroupId(
            @PathVariable("groupId") Long groupId);

}
