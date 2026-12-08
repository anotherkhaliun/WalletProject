package wallet;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class WalletData implements Serializable {
    private double startingBank;
    private double startingCash;
    private List<Record> records = new ArrayList<>();
    private List<Transfer> transfers = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();

    public WalletData(double startingBank, double startingCash) {
        this.startingBank = startingBank;
        this.startingCash = startingCash;

        addDefaultCategories();
    }

    private void addDefaultCategories() {
        // Initializing default Categories of Income
        String[] incomeNames = {"Salary", "Scholarship", "Gift", "Loan",
                "Side hustle", "Sales", "Other"};
        for (String name : incomeNames) {
            categories.add(new Category(name, RecordType.INCOME));
        }
        // Initializing default Categories of Expense
        String[] expenseNames = {"Groceries", "Rent", "Gas", "Education",
        "Gift", "Vacation", "Transportation", "Savings",
        "Restaurant", "Uber eats", "Internet", "Coffee",
        "Household Supplies", "Taxes / Fees", "Drugstore / Pharmacy",
        "Other"};
        for(String name : expenseNames) {
            categories.add(new Category(name, RecordType.EXPENSE));
        }
    }

    // Getters
    public double getStartingBank() { return startingBank; }
    public double getStartingCash() { return startingCash; }
    public List<Record> getRecords() { return records; }
    public List<Transfer> getTransfers() {return transfers; }
    public List<Category> getCategories() { return categories;}
}
