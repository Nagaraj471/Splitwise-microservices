package com.splitwise.balance_service.services;

import com.splitwise.balance_service.clients.ExpenseServiceClient;
import com.splitwise.balance_service.dtos.BalanceResponse;
import com.splitwise.balance_service.dtos.ExpenseResponse;
import com.splitwise.balance_service.dtos.SettlementResponse;
import com.splitwise.balance_service.exceptions.SettleMoneyException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class BalanceService {
        private final ExpenseServiceClient expenseServiceClient;

        public HashMap<Long , BigDecimal> getBalance(Long groupId){
            List<ExpenseResponse> responseList=expenseServiceClient.getExpenseByGroupId(groupId);
            HashMap<Long,BigDecimal> map=new HashMap<>();
            for (ExpenseResponse expense:responseList){
                Long payerId=expense.paidBy();
                BigDecimal payerBalance=map.getOrDefault(payerId,BigDecimal.ZERO);
                map.put(payerId,payerBalance.add(expense.totalAmount()));
                for (var participants:expense.participants()){
                    Long userId=participants.userId();
                    BigDecimal userBalance=map.getOrDefault(userId,BigDecimal.ZERO);
                    map.put(userId,userBalance.subtract(participants.shareAmount()));
                }
            }
            return map;
        }

        public BalanceResponse getBalanceOfUser(Long userId,Long groupId){
            HashMap<Long,BigDecimal> map=getBalance(groupId);
            BigDecimal balance=map.getOrDefault(userId,BigDecimal.ZERO);
           return new BalanceResponse(groupId,
                   userId,
                   balance);

        }

        public List<SettlementResponse> settleMoney(Long groupId){
            HashMap<Long,BigDecimal> balances=getBalance(groupId);
            List<Map.Entry<Long,BigDecimal>> creditors=new ArrayList<>();
            List<Map.Entry<Long,BigDecimal>> debtors=new ArrayList<>();
            for (Map.Entry<Long,BigDecimal> entry:balances.entrySet()){
                if (entry.getValue().compareTo(BigDecimal.ZERO)>0){
                    creditors.add(entry);
                } else if (entry.getValue().compareTo(BigDecimal.ZERO)<0) {
                    debtors.add(entry);
                }
            }

            BigDecimal creditorsSum=BigDecimal.ZERO;
            BigDecimal debitorsSum=BigDecimal.ZERO;
            for (int i = 0; i < creditors.size(); i++) {
               creditorsSum=creditorsSum.add(creditors.get(i).getValue());
            }
            for (int i = 0; i < debtors.size(); i++) {
                debitorsSum=debitorsSum.add(debtors.get(i).getValue().abs());
            }
            if (creditorsSum.compareTo(debitorsSum) !=0 ){
                throw new SettleMoneyException("Money cannot be settled");
            }
            creditors.sort((a,b)-> b.getValue().compareTo(a.getValue()));
            debtors.sort((a,b)->a.getValue().compareTo(b.getValue()));
            List<SettlementResponse> responses=new ArrayList<>();
            int i=0;
            int j=0;
            while (i<creditors.size() && j<debtors.size()){
                Map.Entry<Long,BigDecimal> creditor=creditors.get(i);
                Map.Entry<Long,BigDecimal> debitor=debtors.get(i);
                BigDecimal amount=creditor.getValue().min(debitor.getValue().abs());
                responses.add(new SettlementResponse(
                        debitor.getKey(),
                        creditor.getKey(),
                        amount
                ));
                BigDecimal creditorBalance=creditor.getValue().subtract(amount);
                BigDecimal debtorBalance=debitor.getValue().add(amount);
                creditor.setValue(creditorBalance);
                debitor.setValue(debtorBalance);
                if (creditorBalance.compareTo(BigDecimal.ZERO) == 0) {
                    i++;
                }

                if (debtorBalance.compareTo(BigDecimal.ZERO) == 0) {
                    j++;
                }
            }
            return responses;
        }
}
