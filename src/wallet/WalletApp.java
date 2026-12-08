package wallet;

import java.time.LocalDate;
import javax.swing.*;
import java.awt.*;

public class WalletApp extends JFrame {
    private WalletManager manager;
    private JLabel balanceLabel;
    private javax.swing.table.DefaultTableModel tableModel;
    private JTable table;
    public WalletApp() {
        // Load saved wallet or create a new one
        manager = new WalletManager(new FileManager("wallet.dat"));

        // Load saved wallet from file. If none exists, ask for starting balance
        if (!manager.loadExisting()) {
            askStartingBalances();
        }

        // Window
        setTitle("Wallet App");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Balance label at the top
        balanceLabel = new JLabel("Bank: 0 | Cash: 0 | Total: 0");
        add(balanceLabel, BorderLayout.NORTH);

        //History table
        String[] columns = {"Date", "Type", "Category", "Description", "Account", "Amount"};
        tableModel = new javax.swing.table.DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), java.awt.BorderLayout.CENTER);

        // File menu
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem saveItem = new JMenuItem("Save");
        saveItem.addActionListener(e -> {
            if(manager.save()) {
                JOptionPane.showMessageDialog(this, "Saved");
            } else {
                JOptionPane.showMessageDialog(this, "Could not save");
            }
        });

        // Reseting
        JMenuItem clearAll = new JMenuItem("Clear All Data");
        clearAll.addActionListener(e -> clearAllData());
        fileMenu.add(clearAll);

        // Closing the app
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(saveItem);
        fileMenu.add(clearAll);
        fileMenu.add(exitItem);

        // Add income, expense and transfer
        JMenu transactionMenu = new JMenu("Transactions");
        JMenuItem addIncome = new JMenuItem("Add Income");
        addIncome.addActionListener(e -> showAddIncomeDialog());
        JMenuItem addExpense = new JMenuItem("Add Expense");
        addExpense.addActionListener(e -> showAddExpenseDialog());
        JMenuItem transfer = new JMenuItem("Transfer");
        transfer.addActionListener(e -> showTransferDialog());
        transactionMenu.add(addIncome);
        transactionMenu.add(addExpense);
        transactionMenu.add(transfer);

        // Remove selected item
        JMenuItem removeItem = new JMenuItem("Remove Selected");
        removeItem.addActionListener(e -> removeSelectedRecord());
        transactionMenu.add(removeItem);

        //Add new category
        JMenu categoryMenu = new JMenu("Categories");
        JMenuItem addCategory = new JMenuItem("Add Category");
        addCategory.addActionListener(e -> showAddCategoryDialog());
        categoryMenu.add(addCategory);

        // Add menus to the menu bar
        menuBar.add(fileMenu);
        menuBar.add(transactionMenu);
        menuBar.add(categoryMenu);
        setJMenuBar(menuBar);
        refreshBalances();
        refreshTable();
    }

    // First run: ask starting balances(not counted as income)
    private void askStartingBalances() {
        String bankText = JOptionPane.showInputDialog(this, "Starting bank balance:");
        String cashText = JOptionPane.showInputDialog(this, "Starting cash balance:");

        try {
            double bank = Double.parseDouble(bankText);
            double cash = Double.parseDouble(cashText);
            manager.createNewWallet(bank, cash);
        } catch (NumberFormatException | NullPointerException e) {
            JOptionPane.showMessageDialog(this, "Invalid number, starting with 0 for both.");
            manager.createNewWallet(0, 0);
        }
    }

    // Update balance label
    private void refreshBalances() {
        double bank = manager.getBalance(AccountType.BANK_ACCOUNT);
        double cash = manager.getBalance(AccountType.CASH);
        double total = manager.getTotalBalance();
        balanceLabel.setText("Bank: " + bank + " | Cash: " + cash + " | Total: " + total);
    }

    // Fill table: records first, then transfers
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Record r : manager.getRecords()) {
            tableModel.addRow(new Object[] {
                    r.getDate(),
                    r.getType(),
                    r.getCategory(),
                    r.getDescription(),
                    r.getAccount(),
                    r.getAmount(),
            });
        }
        for(Transfer t : manager.getTransfers()) {
            // Money leaving the "from" account
            tableModel.addRow(new Object[] {
                    t.getDate(),
                    "EXPENSE",
                    "Transfer",
                    "To " + t.getToAccount(),
                    t.getFromAccount(),
                    t.getAmount()
            });
            // Money arriving in the "to" account
            tableModel.addRow(new Object[]{
                    t.getDate(),
                    "INCOME",
                    "Transfer",
                    "From " + t.getFromAccount(),
                    t.getToAccount(),
                    t.getAmount()
            });
        }
    }

    // Shows form, parses input, adds income via manager, refreshes view
    private void showAddIncomeDialog() {
        JTextField amountField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField descriptionField = new JTextField();
        JComboBox<Category> categoryBox = new JComboBox<>(manager.getCategories(RecordType.INCOME).toArray(new Category[0]));
        JComboBox<AccountType> accountBox = new JComboBox<>(AccountType.values());

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);

        panel.add(new JLabel("Date:"));
        panel.add(dateField);

        panel.add(new JLabel("Description:"));
        panel.add(descriptionField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);

        panel.add(new JLabel("Account:"));
        panel.add(accountBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Income", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;   // user pressed Cancel

        try {
            double amount = Double.parseDouble(amountField.getText());
            LocalDate date = LocalDate.parse(dateField.getText());
            Category c = (Category) categoryBox.getSelectedItem();
            AccountType account = (AccountType) accountBox.getSelectedItem();
            manager.addIncome(amount,date, descriptionField.getText(), c.getName(), account);
            refreshTable();
            refreshBalances();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Amount must be a number");
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,"Date must look like 2026-12-01");
        } catch (IllegalArgumentException e) {
           JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Same as income; manager blocks it if balance is too low
    private void showAddExpenseDialog() {
        JTextField amountField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField descriptionField = new JTextField();
        JComboBox<Category> categoryBox = new JComboBox<>(manager.getCategories(RecordType.EXPENSE).toArray(new Category[0]));
        JComboBox<AccountType> accountBox = new JComboBox<>(AccountType.values());

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);

        panel.add(new JLabel("Date:"));
        panel.add(dateField);

        panel.add(new JLabel("Description:"));
        panel.add(descriptionField);

        panel.add(new JLabel("Category:"));
        panel.add(categoryBox);

        panel.add(new JLabel("Account:"));
        panel.add(accountBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Expense", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;   // user pressed Cancel

        try {
            double amount = Double.parseDouble(amountField.getText());
            LocalDate date = LocalDate.parse(dateField.getText());
            Category c = (Category) categoryBox.getSelectedItem();
            AccountType account = (AccountType) accountBox.getSelectedItem();
            manager.addExpense(amount,date, descriptionField.getText(), c.getName(), account);
            refreshTable();
            refreshBalances();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Amount must be a number");
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,"Date must look like 2026-12-01");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Shows from/to form, manager moves money, total stays same
    private void showTransferDialog() {
        JTextField amountField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JComboBox<AccountType> fromBox = new JComboBox<>(AccountType.values());
        JComboBox<AccountType> toBox = new JComboBox<>(AccountType.values());
        toBox.setSelectedItem(AccountType.CASH);

        JPanel panel = new JPanel(new GridLayout(0, 2));
        // TODO: 4 label + field pairs: Amount, Date, From, To
        panel.add(new JLabel("Amount:"));
        panel.add(amountField);

        panel.add(new JLabel("Date:"));
        panel.add(dateField);

        panel.add(new JLabel("From:"));
        panel.add(fromBox);

        panel.add(new JLabel("To:"));
        panel.add(toBox);
        int result = JOptionPane.showConfirmDialog(this, panel, "Transfer",
                JOptionPane.OK_CANCEL_OPTION);
        if(result != JOptionPane.OK_OPTION) return;

        try {
            double amount = Double.parseDouble(amountField.getText());
            LocalDate date = LocalDate.parse(dateField.getText());
            AccountType fromAccount = (AccountType) fromBox.getSelectedItem();
            AccountType toAccount = (AccountType) toBox.getSelectedItem();
            manager.transfer(date, fromAccount, toAccount, amount);
            refreshBalances();
            refreshTable();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Amount must be a number");
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,"Date must look like 2026-12-01");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Shows name/type form, manager rejects empty or duplicate names
    private void showAddCategoryDialog() {
        JTextField nameField = new JTextField();
        JComboBox<RecordType> typeBox = new JComboBox<>(RecordType.values());

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Type:"));
        panel.add(typeBox);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Category",
                JOptionPane.OK_CANCEL_OPTION);
        if(result != JOptionPane.OK_OPTION) return;

        try {
            manager.addCategory(nameField.getText(), (RecordType) typeBox.getSelectedItem());
            JOptionPane.showMessageDialog(this, "Category added");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Remove selected record after confirm
    private void removeSelectedRecord() {
        int row = table.getSelectedRow();     // -1 means nothing selected

        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record first");
            return;
        }

        if(row >= manager.getRecords().size()) {
            int index = (row - manager.getRecords().size()) / 2;
            Transfer t = manager.getTransfers().get(index);

            int answer = JOptionPane.showConfirmDialog(this, "Remove this transfer?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(answer != JOptionPane.YES_OPTION) return;

            try {
                manager.removeTransfer(t);
                refreshTable();
                refreshBalances();
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
            return;
        }
        Record r = manager.getRecords().get(row);

        int answer = JOptionPane.showConfirmDialog(this, "Remove this record?", "Confirm", JOptionPane.YES_NO_OPTION);

        if(answer != JOptionPane.YES_OPTION) return;

        try {
            manager.removeRecord(r);
            refreshTable();
            refreshBalances();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Clears everything: new empty wallet with 0 balances
    private void clearAllData() {
        int answer = JOptionPane.showConfirmDialog(this, "Delete all data and start from 0?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if(answer != JOptionPane.YES_OPTION) return;
        manager.createNewWallet(0,0);
        manager.save();
        refreshTable();
        refreshBalances();
    }
}
