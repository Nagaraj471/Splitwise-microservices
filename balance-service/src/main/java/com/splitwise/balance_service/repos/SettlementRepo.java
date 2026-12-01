package com.splitwise.balance_service.repos;

import com.splitwise.balance_service.entities.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepo extends JpaRepository<Settlement,Long> {

}
