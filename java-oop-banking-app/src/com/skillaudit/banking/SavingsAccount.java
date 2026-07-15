package com.skillaudit.banking;

/**
 * Earns interest but must never drop below a minimum balance.
 * Overrides withdraw() with its own rule (polymorphism) and implements
 * InterestBearing to opt into interest accrual.
 */
public class SavingsAccount extends Account implements InterestBearing {

    private static final double MINIMUM_BALANCE = 100.0;
    private final double interestRate;

    public SavingsAccount(String ownerName, double openingBalance, double interestRate) {
        super(ownerName, openingBalance);
        if (openingBalance < MINIMUM_BALANCE) {
            throw new IllegalArgumentException("Savings accounts require an opening balance of at least ₹" + MINIMUM_BALANCE);
        }
        this.interestRate = interestRate;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new InsufficientFundsException(String.format(
                    "Withdrawal denied: savings balance cannot fall below ₹%.2f", MINIMUM_BALANCE));
        }
        recordWithdrawal(amount);
    }

    @Override
    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public void applyInterest() {
        double interest = getBalance() * interestRate;
        recordInterest(interest);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}
