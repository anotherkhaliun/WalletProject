package tests;

import wallet.*;
import org.junit.jupiter.api.*;
import java.io.File;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class StatisticsManagerTest {
    private WalletManager manager;
    private StatisticsManager stats;
    private final String FILE = "test-stats.dat";

    @BeforeEach
    void setUp() {

        manager = new WalletManager(new FileManager(FILE));
        manager.createNewWallet(3000, 200);
        stats = new StatisticsManager(manager);
    }

    @AfterEach
    void cleanUp() {
        new File(FILE).delete();
    }

    @Test
    void totalIncomeAddsAllIncomes() {
        manager.addIncome(200, LocalDate.now(), "Extra hours","Salary", AccountType.BANK_ACCOUNT);
        manager.addIncome(50, LocalDate.now(), "Recycling","Other", AccountType.CASH);
        assertEquals(250, stats.getTotalIncome());
    }

    @Test
    void totalExpenseAddsAllExpenses() {
        manager.addExpense(100, LocalDate.now(), "Dinner date","Restaurant", AccountType.BANK_ACCOUNT);
        manager.addExpense(10, LocalDate.now(), "Breakfast","Groceries", AccountType.CASH);
        assertEquals(110, stats.getTotalExpense());
    }
}
