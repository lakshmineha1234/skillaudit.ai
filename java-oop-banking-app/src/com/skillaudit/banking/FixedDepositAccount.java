package com.skillaudit.banking;

/**
 * Locks a lump sum for a fixed term in exchange for a higher interest rate.
 * withdraw() is overridden to reject any withdrawal before maturity,
 * the strictest rule of the three account types.
 */
public class FixedDepositAccount extends Account implements InterestBearing {

    private final double interestRate;
    private final int termMonths;
    private int monthsElapsed = 0;

    public FixedDepositAccount(String ownerName, double openingBalance, double interestRate, int termMonths) {
        super(ownerName, openingBalance);
        if (openingBalance <= 0) {
            throw new IllegalArgumentException("Fixed deposits require a positive opening balance");
        }
        if (termMonths <= 0) {
            throw new IllegalArgumentException("Term must be at least 1 month");
        }
        this.interestRate = interestRate;
        this.termMonths = termMonths;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (monthsElapsed < termMonths) {
            throw new InsufficientFundsException(String.format(
                    "Withdrawal denied: funds are locked for %d more month(s)", termMonths - monthsElapsed));
        }
        if (amount > getBalance()) {
            throw new InsufficientFundsException("Withdrawal denied: insufficient balance");
        }
        recordWithdrawal(amount);
    }

    @Override
    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public void applyInterest() {
        monthsElapsed++;
        double monthlyInterest = getBalance() * (interestRate / 12);
        recordInterest(monthlyInterest);
    }

    public boolean isMatured() {
        return monthsElapsed >= termMonths;
    }

    @Override
    public String getAccountType() {
        return "Fixed Deposit";
    }
}
