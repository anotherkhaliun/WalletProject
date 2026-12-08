package tests;

import wallet.*;
import wallet.Record;
import org.junit.jupiter.api.*;
import java.io.File;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class WalletManagerTest {
    private WalletManager manager;
    private final String FILE = "test-wallet.dat";

    @BeforeEach
    void setUp() {
        manager = new WalletManager(new FileManager(FILE));
        manager.createNewWallet(500, 30);
    }

    @AfterEach
    void cleanUp() {
        new File(FILE).delete();
    }

    @Test
    void addIncomeIncreasesBalance() {
        manager.addIncome(3000, LocalDate.now(), "Job", "Salary", AccountType.BANK_ACCOUNT);
        assertEquals(3500, manager.getBalance(AccountType.BANK_ACCOUNT));
    }

    @Test
    void addExpenseDecreasesBalance() {
        manager.addExpense(25, LocalDate.now(), "Lunch", "Restaurant", AccountType.CASH);
        assertEquals(5, manager.getBalance(AccountType.CASH));
    }

    @Test
    void expenseTooBigThrows() {
        assertThrows(IllegalArgumentException.class, () -> manager.addExpense(3599, LocalDate.now(),
                "Washing machine", "Household Supplies", AccountType.BANK_ACCOUNT));
    }

    @Test
    void transferMovesMoneyButTotalStaysSame() {
        manager.transfer(LocalDate.now(), AccountType.BANK_ACCOUNT, AccountType.CASH, 200);
        assertEquals(300, manager.getBalance(AccountType.BANK_ACCOUNT));
        assertEquals(230, manager.getBalance(AccountType.CASH));
        assertEquals(530, manager.getTotalBalance());
    }

    @Test
    void transferToSameAccountThrows() {
        assertThrows(IllegalArgumentException.class, () -> manager.transfer(LocalDate.now(), AccountType.BANK_ACCOUNT,
                AccountType.BANK_ACCOUNT, 10));
    }

    @Test
    void duplicateCategoryThrows() {
        assertThrows(IllegalArgumentException.class, () -> manager.addCategory("Salary", RecordType.INCOME));
    }

    @Test
    void saveAndLoadKeepsData() {
        manager.addIncome(500, LocalDate.now(), "Lottery", "Other", AccountType.BANK_ACCOUNT);
        WalletManager newManager = new WalletManager(new FileManager(FILE));
        assertTrue(newManager.loadExisting());
        assertEquals(1000, newManager.getBalance(AccountType.BANK_ACCOUNT));
    }

    @Test
    void removeTransferGivesMoneyBack() {
        manager.transfer(LocalDate.now(), AccountType.BANK_ACCOUNT, AccountType.CASH, 200);
        Transfer t = manager.getTransfers().get(0);
        manager.removeTransfer(t);
        assertEquals(500, manager.getBalance(AccountType.BANK_ACCOUNT));
    }
}
