package tests;

import wallet.*;
import org.junit.jupiter.api.*;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;

public class FileManagerTest {
    private FileManager fileManager;
    private final String FILE = "test-file.dat";

    @BeforeEach
    void setUp() {
        fileManager = new FileManager(FILE);
    }

    @AfterEach
    void cleanUp() {
        new File(FILE).delete();
    }

    @Test
    void fileDoesNotExistAtStart() {
        assertFalse(fileManager.fileExists());
    }

    @Test
    void saveThenLoadKeepsStartingBalances() {
        WalletData data = new WalletData(100, 10);
        assertTrue(fileManager.save(data));
        WalletData loaded = fileManager.load();
        assertEquals(100, loaded.getStartingBank());
    }
}