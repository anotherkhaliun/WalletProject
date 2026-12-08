package tests;

import wallet.*;
import org.junit.jupiter.api.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

public class TransferTest {

    @Test
    void transferKeepsItsValues() {
        Transfer t = new Transfer(LocalDate.now(), AccountType.BANK_ACCOUNT, AccountType.CASH, 20);
        assertEquals(AccountType.BANK_ACCOUNT, t.getFromAccount());
        assertEquals(AccountType.CASH, t.getToAccount());

        assertEquals(20, t.getAmount());
    }
}