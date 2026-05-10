package com.java.kata.Sk.domain.model.customer;


import com.java.kata.Sk.domain.exception.InsufficientFundsException;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class Customer {
    private Long id;
    private String fullName;
    private String email;
    private String password;
    private BigDecimal budget;



    public void debit(BigDecimal amount) {
        if (this.budget.compareTo(amount) < 0) {
            throw new InsufficientFundsException(this.budget, amount);
        }
        this.budget = this.budget.subtract(amount);
    }


    public void credit(BigDecimal amount) {
        this.budget = this.budget.add(amount);
    }
    public void secureFunds(BigDecimal totalCommitment, BigDecimal alreadyLockedAmount) {
        if (totalCommitment.compareTo(alreadyLockedAmount) <= 0) {
            return;
        }

        BigDecimal amountToPay = totalCommitment.subtract(alreadyLockedAmount);

        if (this.budget.compareTo(amountToPay) < 0) {
            throw new InsufficientFundsException(this.budget, amountToPay);
        }

        this.budget = this.budget.subtract(amountToPay);
    }
    public void releaseFunds(BigDecimal totalLocked, BigDecimal finalPriceToPay) {
        if (totalLocked.compareTo(finalPriceToPay) > 0) {
            BigDecimal refundAmount = totalLocked.subtract(finalPriceToPay);
            this.budget = this.budget.add(refundAmount);
        }
    }
}
