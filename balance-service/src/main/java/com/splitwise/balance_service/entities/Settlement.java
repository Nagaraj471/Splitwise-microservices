
package com.splitwise.balance_service.entities;

import com.splitwise.balance_service.enums.Status;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "settlements")
@Getter
public class Settlement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Column(nullable = false)
    private Long groupId;

    @Column(nullable = false)
    private Long fromUserId;

    @Column(nullable = false)
    private Long toUserId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void complete(){
        if (status != Status.PENDING) {
            throw new IllegalStateException(
                    "Only pending settlements can be completed"
            );
        }

            status=Status.COMPLETED;

    }

    public void reject(){
        if (status != Status.PENDING) {
            throw new IllegalStateException(
                    "Only pending settlements can be rejected"
            );
        }

            status=Status.REJECTED;

    }

    protected Settlement(){

    }

    public static Settlement create(
            Long groupId,
            Long fromUserId,
            Long toUserId,
            BigDecimal amount
    ){
        Settlement settlement=new Settlement();
        settlement.groupId=groupId;
        settlement.toUserId=toUserId;
        settlement.fromUserId=fromUserId;
        settlement.status=Status.PENDING;
        settlement.amount=amount;
        return settlement;
    }
}
