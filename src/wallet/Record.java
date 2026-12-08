package wallet;

import java.time.LocalDate;
import java.io.Serializable;

public class Record implements Serializable {
    private LocalDate date;
    private RecordType type;
    private String category;
    private String description;
    private double amount;
    private AccountType account;

    public Record(LocalDate date, RecordType type,
                  String category, String description, double amount,
                  AccountType account) {
        this.date = date;
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.account = account;
    }

    //Getters
    public LocalDate getDate() {
        return date;
    }
    public RecordType getType() {
        return type;
    }
    public String getCategory() {
        return category;
    }
    public String getDescription() { return description; }
    public double getAmount() {
        return amount;
    }
    public AccountType getAccount() {
        return account;
    }

    //Setters
    public void setDate(LocalDate date) {
        this.date = date;
    }
    public void setType(RecordType type) {
        this.type = type;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setAmount(double amount) {
        this.amount = amount;
    }
    public void setAccount(AccountType account) {
        this.account = account;
    }
}
