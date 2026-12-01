package com.splitwise.balance_service.services;

import com.splitwise.balance_service.repos.SettlementRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class SettlementService {
    private final SettlementRepo settlementRepo;

}
