package wallet;

public class StatisticsManager {
    private WalletManager manager;

    public StatisticsManager(WalletManager manager) {
        this.manager = manager;
    }

    public double getTotalIncome() {
        double total = 0;
        for(Record r : manager.getRecords()) {
            if(r.getType() == RecordType.INCOME) {
                total += r.getAmount();
            }
        }
        return total;
    }

    public double getTotalExpense() {
        double total = 0;
        for(Record r : manager.getRecords()) {
            if(r.getType() == RecordType.EXPENSE) {
                total += r.getAmount();
            }
        }
        return total;
    }
}