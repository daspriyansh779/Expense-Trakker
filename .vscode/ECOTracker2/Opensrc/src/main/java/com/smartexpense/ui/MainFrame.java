package com.smartexpense.ui;

import com.smartexpense.model.Transaction;
import com.smartexpense.service.ExpenseManager;
import com.smartexpense.storage.CsvStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class MainFrame extends JFrame {

    private final ExpenseManager manager;

    private final DefaultTableModel tableModel;

    private final JTable table;

    private final JLabel incomeValue = new JLabel();
    private final JLabel expenseValue = new JLabel();
    private final JLabel balanceValue = new JLabel();

    private final JComboBox<String> filterBox =
        new JComboBox<>(
            new String[]{
                "All transactions",
                "Income only",
                "Expenses only"
            }
        );

    private final Color background =
        new Color(244, 247, 251);

    private final Color navy =
        new Color(28, 43, 68);

    private final Color green =
        new Color(22, 135, 94);

    private final Color red =
        new Color(198, 66, 66);

    public MainFrame() {

        super("Smart Expense Tracker");

        ExpenseManager loaded;

        try {

            loaded = new ExpenseManager(
                new CsvStorage()
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                null,
                "Could not load saved transactions:\n"
                    + ex.getMessage(),
                "Storage error",
                JOptionPane.ERROR_MESSAGE
            );

            loaded = null;
        }

        manager = loaded;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1000, 680);

        setMinimumSize(new Dimension(820, 580));

        setLocationRelativeTo(null);

        getContentPane().setBackground(background);

        setLayout(new BorderLayout());

        tableModel = new DefaultTableModel(
            new String[]{
                "Date",
                "Type",
                "Category",
                "Description",
                "Amount",
                "ID"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        buildUi();

        refreshAll();
    }

    private void buildUi() {

        JPanel header = new JPanel(
            new BorderLayout()
        );

        header.setBackground(navy);

        header.setBorder(
            new EmptyBorder(22, 28, 22, 28)
        );

        JPanel titles = new JPanel();

        titles.setOpaque(false);

        titles.setLayout(
            new BoxLayout(
                titles,
                BoxLayout.Y_AXIS
            )
        );

        JLabel title = new JLabel(
            "Smart Expense Tracker"
        );

        title.setForeground(Color.WHITE);

        title.setFont(
            new Font("SansSerif", Font.BOLD, 26)
        );

        JLabel subtitle = new JLabel(
            "A simple view of where your money goes."
        );

        subtitle.setForeground(
            new Color(205, 216, 231)
        );

        titles.add(title);

        titles.add(Box.createVerticalStrut(5));

        titles.add(subtitle);

        header.add(titles, BorderLayout.WEST);

        JButton addButton =
            new JButton("+ Add transaction");

        styleButton(addButton, green);

        addButton.addActionListener(
            e -> showAddDialog()
        );

        header.add(addButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(
            new BorderLayout(0, 18)
        );

        content.setBackground(background);

        content.setBorder(
            new EmptyBorder(22, 26, 22, 26)
        );

        content.add(
            buildSummaryCards(),
            BorderLayout.NORTH
        );

        content.add(
            buildTransactionsPanel(),
            BorderLayout.CENTER
        );

        add(content, BorderLayout.CENTER);

        JLabel footer = new JLabel(
            "  Data is saved locally on this computer."
        );

        footer.setOpaque(true);

        footer.setBackground(Color.WHITE);

        footer.setForeground(
            new Color(100, 112, 128)
        );

        footer.setBorder(
            new EmptyBorder(9, 14, 9, 14)
        );

        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildSummaryCards() {

        JPanel cards = new JPanel(
            new GridLayout(1, 3, 14, 0)
        );

        cards.setOpaque(false);

        cards.add(
            summaryCard(
                "TOTAL INCOME",
                incomeValue,
                green
            )
        );

        cards.add(
            summaryCard(
                "TOTAL EXPENSES",
                expenseValue,
                red
            )
        );

        cards.add(
            summaryCard(
                "CURRENT BALANCE",
                balanceValue,
                navy
            )
        );

        return cards;
    }

    private JPanel summaryCard(
            String heading,
            JLabel value,
            Color accent) {

        JPanel card = new JPanel();

        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(
                    0, 4, 0, 0, accent
                ),
                new EmptyBorder(16, 18, 16, 18)
            )
        );

        card.setLayout(
            new BoxLayout(
                card,
                BoxLayout.Y_AXIS
            )
        );

        JLabel label = new JLabel(heading);

        label.setForeground(
            new Color(112, 124, 140)
        );

        label.setFont(
            new Font("SansSerif", Font.BOLD, 11)
        );

        value.setForeground(accent);

        value.setFont(
            new Font("SansSerif", Font.BOLD, 23)
        );

        card.add(label);

        card.add(Box.createVerticalStrut(10));

        card.add(value);

        return card;
    }

    private JPanel buildTransactionsPanel() {

        JPanel panel = new JPanel(
            new BorderLayout(0, 12)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            new EmptyBorder(17, 17, 17, 17)
        );

        JPanel top = new JPanel(
            new BorderLayout()
        );

        top.setOpaque(false);

        JLabel heading = new JLabel(
            "Recent transactions"
        );

        heading.setFont(
            new Font("SansSerif", Font.BOLD, 17)
        );

        heading.setForeground(navy);

        top.add(heading, BorderLayout.WEST);

        JPanel actions = new JPanel(
            new FlowLayout(
                FlowLayout.RIGHT, 8, 0
            )
        );

        actions.setOpaque(false);

        filterBox.addActionListener(
            e -> refreshTable()
        );

        actions.add(filterBox);

        JButton deleteButton =
            new JButton("Delete selected");

        styleButton(deleteButton, red);

        deleteButton.addActionListener(
            e -> deleteSelected()
        );

        actions.add(deleteButton);

        top.add(actions, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        table.setRowHeight(31);

        table.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        table.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        table.getTableHeader()
             .setReorderingAllowed(false);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setFillsViewportHeight(true);

        table.removeColumn(
            table.getColumnModel().getColumn(5)
        );

        JScrollPane scroll =
            new JScrollPane(table);

        scroll.setBorder(
            BorderFactory.createLineBorder(
                new Color(229, 234, 241)
            )
        );

        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void showAddDialog() {

        JTextField dateField =
            new JTextField(
                LocalDate.now().toString(), 12
            );

        JComboBox<Transaction.Type> typeBox =
            new JComboBox<>(
                Transaction.Type.values()
            );

        String[] categories = {
            "Food",
            "Transport",
            "Shopping",
            "Bills",
            "Salary",
            "Freelance",
            "Entertainment",
            "Health",
            "Education",
            "Other"
        };

        JComboBox<String> categoryBox =
            new JComboBox<>(categories);

        JTextField descriptionField =
            new JTextField(18);

        JTextField amountField =
            new JTextField(12);

        JPanel form = new JPanel(
            new GridLayout(0, 2, 9, 10)
        );

        form.add(new JLabel("Date (YYYY-MM-DD):"));
        form.add(dateField);

        form.add(new JLabel("Type:"));
        form.add(typeBox);

        form.add(new JLabel("Category:"));
        form.add(categoryBox);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Amount:"));
        form.add(amountField);

        int result =
            JOptionPane.showConfirmDialog(
                this,
                form,
                "Add transaction",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            LocalDate date =
                LocalDate.parse(
                    dateField.getText().trim()
                );

            BigDecimal amount =
                new BigDecimal(
                    amountField.getText().trim()
                );

            Transaction transaction =
                new Transaction(
                    date,
                    (Transaction.Type)
                        typeBox.getSelectedItem(),
                    (String)
                        categoryBox.getSelectedItem(),
                    descriptionField.getText(),
                    amount
                );

            manager.add(transaction);

            refreshAll();

        } catch (DateTimeParseException ex) {

            showError(
                "Enter the date in YYYY-MM-DD format."
            );

        } catch (NumberFormatException ex) {

            showError(
                "Enter a valid amount, for example 250.50."
            );

        } catch (IllegalArgumentException ex) {

            showError(ex.getMessage());

        } catch (IOException ex) {

            showError(
                "Could not save transaction: "
                    + ex.getMessage()
            );
        }
    }

    private void deleteSelected() {

        int row = table.getSelectedRow();

        if (row < 0) {

            showError(
                "Select a transaction first."
            );

            return;
        }

        int modelRow =
            table.convertRowIndexToModel(row);

        String id =
            (String) tableModel.getValueAt(
                modelRow, 5
            );

        int confirm =
            JOptionPane.showConfirmDialog(
                this,
                "Delete this transaction?",
                "Confirm delete",
                JOptionPane.YES_NO_OPTION
            );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            manager.delete(id);

            refreshAll();

        } catch (IOException ex) {

            showError(
                "Could not delete transaction: "
                    + ex.getMessage()
            );
        }
    }

    private void refreshAll() {

        if (manager == null) {
            return;
        }

        NumberFormat currency =
            NumberFormat.getCurrencyInstance(
                new Locale("en", "IN")
            );

        incomeValue.setText(
            currency.format(
                manager.getTotal(
                    Transaction.Type.INCOME
                )
            )
        );

        expenseValue.setText(
            currency.format(
                manager.getTotal(
                    Transaction.Type.EXPENSE
                )
            )
        );

        balanceValue.setText(
            currency.format(
                manager.getBalance()
            )
        );

        refreshTable();
    }

    private void refreshTable() {

        if (manager == null) {
            return;
        }

        tableModel.setRowCount(0);

        String filter =
            (String) filterBox.getSelectedItem();

        List<Transaction> items =
            manager.getTransactions();

        for (Transaction t : items) {

            if ("Income only".equals(filter)
                    && t.getType()
                    != Transaction.Type.INCOME) {
                continue;
            }

            if ("Expenses only".equals(filter)
                    && t.getType()
                    != Transaction.Type.EXPENSE) {
                continue;
            }

            tableModel.addRow(
                new Object[]{
                    t.getDate(),
                    t.getType(),
                    t.getCategory(),
                    t.getDescription(),
                    NumberFormat.getCurrencyInstance(
                        new Locale("en", "IN")
                    ).format(t.getAmount()),
                    t.getId()
                }
            );
        }
    }

    private void styleButton(
            JButton button,
            Color color) {

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        button.setBorder(
            new EmptyBorder(11, 16, 11, 16)
        );

        button.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Please check",
            JOptionPane.WARNING_MESSAGE
        );
    }
}