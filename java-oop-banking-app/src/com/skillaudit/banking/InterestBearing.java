package com.skillaudit.banking;

/**
 * Contract for any account that can accrue interest.
 * Implemented selectively (SavingsAccount, FixedDepositAccount) to show
 * that abstraction in Java is not limited to abstract classes alone.
 */
public interface InterestBearing {
    double getInterestRate();
    void applyInterest();
}
