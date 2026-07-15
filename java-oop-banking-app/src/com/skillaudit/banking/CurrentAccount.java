package com.skillaudit.banking;

/**
 * A day-to-day account that allows spending into a pre-agreed overdraft.
 * Does NOT implement InterestBearing, showing that abstraction lets
 * different subclasses opt in or out of shared behavior.
 */
public class CurrentAccount extends Account {

    private final double overdraftLimit;

    public CurrentAccount(String ownerName, double openingBalance, double overdraftLimit) {
        super(ownerName, openingBalance);
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        if (getBalance() - amount < -overdraftLimit) {
            throw new InsufficientFundsException(String.format(
                    "Withdrawal denied: exceeds overdraft limit of ₹%.2f", overdraftLimit));
        }
        recordWithdrawal(amount);
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Current";
    }
}
