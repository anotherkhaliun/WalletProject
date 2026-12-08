package wallet;

import java.time.LocalDate;
import java.io.Serializable;

public class Transfer implements Serializable{
    private LocalDate date;
    private AccountType fromAccount;
    private AccountType toAccount;
    private double amount;

    public Transfer(LocalDate date, AccountType fromAccount, AccountType toAccount,
                    double amount) {
        this.date = date;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
    }

    //Getters
    public LocalDate getDate() {
        return date;
    }
    public AccountType getFromAccount() { return fromAccount; }
    public AccountType getToAccount() { return toAccount; }
    public double getAmount() { return amount; }

    //Setters
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public void setFromAccount(AccountType fromAccount) {
        this.fromAccount = fromAccount;
    }
    public void setToAccount(AccountType toAccount) { this.toAccount = toAccount; }
    public void setAmount(double amount) {
        this.amount = amount;
    }
}

