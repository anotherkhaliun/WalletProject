package wallet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WalletManager {
    private WalletData data;
    private FileManager fileManager;

    public WalletManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    public boolean loadExisting() {
        if(!fileManager.fileExists()) {
            return false;
        }
        data = fileManager.load();
        return data != null;
    }

    public void createNewWallet(double startingBank, double startingCash) {
        data = new WalletData(startingBank, startingCash);
        fileManager.save(data);
    }

    public boolean save() {
        return fileManager.save(data);
    }

    public double getBalance(AccountType account) {
        double balance;
        if(account == AccountType.BANK_ACCOUNT) {
            balance = data.getStartingBank();
        } else {
            balance = data.getStartingCash();
        }

        for (Record r : data.getRecords()) {
            if(r.getAccount() != account) continue;
            if(r.getType() == RecordType.INCOME) {
                balance += r.getAmount();
            } else {
                balance -= r.getAmount();
            }
        }

        for (Transfer t : data.getTransfers()) {
            if(t.getFromAccount() == account) {
                balance -= t.getAmount();
            } else {
                balance += t.getAmount();
            }
        }
        return balance;
    }

    public double getTotalBalance() {
        return getBalance(AccountType.BANK_ACCOUNT) + getBalance(AccountType.CASH);
    }

    public void addIncome(double amount, LocalDate date, String description,
                          String category, AccountType account) {
        if(amount <= 0) throw new IllegalArgumentException("Amount must be positive");

        data.getRecords().add(new Record(date, RecordType.INCOME, category, description, amount, account));
        save();
    }

    public void addExpense(double amount, LocalDate date, String description,
                           String category, AccountType account) {
        if(amount <= 0) throw new IllegalArgumentException("Amount must be positive");

        if(amount > getBalance(account)) throw new IllegalArgumentException(("Not enough money in this account"));
        data.getRecords().add(new Record(date, RecordType.EXPENSE, category, description, amount, account));
        save();
    }

    public void transfer(LocalDate date, AccountType fromAccount, AccountType toAccount, double amount) {
        if(fromAccount == toAccount) throw new IllegalArgumentException("Choose two different accounts");

        if(amount <= 0) throw new IllegalArgumentException("Amount must be positive");

        if(amount > getBalance(fromAccount)) throw new IllegalArgumentException(("Not enough money in this account"));

        data.getTransfers().add(new Transfer(date, fromAccount, toAccount, amount));

        save();
    }

    public void addCategory(String name, RecordType type) {
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Category name is required");
        name = name.trim();

        for (Category c : data.getCategories()) {
            if(c.getType() == type && c.getName().equalsIgnoreCase(name)) throw new IllegalArgumentException("Category already exists");
        }

        data.getCategories().add(new Category(name, type));

        save();
    }

    public void removeRecord(Record record) {
        if(record.getType() == RecordType.INCOME && record.getAmount() > getBalance(record.getAccount()))
            throw new IllegalArgumentException("Cannot remove: balance would become negative");
        data.getRecords().remove(record);

        save();
    }

    public void removeTransfer(Transfer transfer) {
        if(transfer.getAmount() > getBalance(transfer.getToAccount()))
            throw new IllegalArgumentException("Cannot remove: not enough money in " + transfer.getToAccount());
        data.getTransfers().remove(transfer);
        save();
    }

    public List<Record> getRecords() {
        return data.getRecords();
    }

    public List<Transfer> getTransfers() {
        return data.getTransfers();
    }

    public List<Category> getCategories(RecordType type) {
        List<Category> result = new ArrayList<>();
        for(Category c : data.getCategories()){
            if(c.getType() == type) {
                result.add(c);
            }
        }
        return result;
    }
}