package equiptrack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private final InventoryManager manager;
    private final String username;
    private final String role;

    private DefaultTableModel invModel;
    private DefaultTableModel txModel;
    private JComboBox<Equipment> cmbEquipment;
    private JTextField txtBorrower;
    private JSpinner spnDays;
    private JTable txTable;

    public DashboardFrame(InventoryManager manager, String username, String role) {
        this.manager = manager;
        this.username = username;
        this.role = role;

        setTitle("EquipTrack Dashboard - " + username + " (" + role + ")");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        initHeader();
        initTabs();
        refreshAll();
    }

    private void initHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 41, 66));
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JLabel lblTitle = new JLabel("EquipTrack — Campus Equipment Borrowing System");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JLabel lblUser = new JLabel("Logged in: " + username + " [" + role + "]");
        lblUser.setForeground(new Color(226, 232, 240));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame(manager).setVisible(true);
        });
        right.add(lblUser);
        right.add(btnLogout);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    private void initTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Equipment Inventory", createInventoryPanel());
        tabs.addTab("Borrow Equipment", createBorrowPanel());
        tabs.addTab("Transactions & Returns", createTransactionsPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        invModel = new DefaultTableModel(new String[]{"Item Code", "Item Name", "Category", "Total Qty", "Available Qty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(invModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        if ("Custodian/Admin".equals(role)) {
            JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            addPanel.setBorder(BorderFactory.createTitledBorder("Add New Equipment (Custodian Only)"));
            JTextField txtCode = new JTextField(7);
            JTextField txtName = new JTextField(14);
            JTextField txtCat = new JTextField(10);
            JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            JButton btnAdd = new JButton("Add Item");

            btnAdd.addActionListener(e -> {
                boolean ok = manager.addEquipment(txtCode.getText().trim(), txtName.getText().trim(),
                        txtCat.getText().trim(), (Integer) spnQty.getValue());
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Equipment added successfully.");
                    txtCode.setText(""); txtName.setText(""); txtCat.setText("");
                    refreshAll();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid input or duplicate item code.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });

            addPanel.add(new JLabel("Code:")); addPanel.add(txtCode);
            addPanel.add(new JLabel("Name:")); addPanel.add(txtName);
            addPanel.add(new JLabel("Category:")); addPanel.add(txtCat);
            addPanel.add(new JLabel("Qty:")); addPanel.add(spnQty);
            addPanel.add(btnAdd);
            panel.add(addPanel, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtBorrower = new JTextField(username, 20);
        txtBorrower.setEditable(false);
        cmbEquipment = new JComboBox<>();
        spnDays = new JSpinner(new SpinnerNumberModel(3, 1, 14, 1));
        JButton btnSubmit = new JButton("Submit Borrow Request");

        btnSubmit.addActionListener(e -> {
            Equipment selected = (Equipment) cmbEquipment.getSelectedItem();
            String borrower = txtBorrower.getText().trim();
            if (borrower.isEmpty() || selected == null) {
                JOptionPane.showMessageDialog(this, "Please enter borrower name and select an item.");
                return;
            }
            String txId = manager.createBorrowRequest(borrower, selected, (Integer) spnDays.getValue());
            if (txId != null) {
                JOptionPane.showMessageDialog(this, "Request submitted! Ticket ID: " + txId + " (Status: Pending)");
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Item is currently out of stock.", "Stock Guard", JOptionPane.WARNING_MESSAGE);
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Logged-in Student:"), gbc);
        gbc.gridx = 1; panel.add(txtBorrower, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Select Equipment:"), gbc);
        gbc.gridx = 1; panel.add(cmbEquipment, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Borrow Duration (Days):"), gbc);
        gbc.gridx = 1; panel.add(spnDays, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panel.add(btnSubmit, gbc);

        return panel;
    }

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txModel = new DefaultTableModel(new String[]{"Tx ID", "Borrower", "Equipment", "Borrow Date", "Due Date", "Status", "Return Cond."}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        txTable = new JTable(txModel);
        panel.add(new JScrollPane(txTable), BorderLayout.CENTER);

        if ("Custodian/Admin".equals(role)) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnApprove = new JButton("Approve Selected Request");
            JButton btnReject = new JButton("Reject Selected Request");
            JButton btnReturn = new JButton("Log Return");

            btnApprove.addActionListener(e -> {
                int row = txTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select a pending transaction first.");
                    return;
                }
                String txId = txModel.getValueAt(row, 0).toString();
                if (manager.approveRequest(txId)) {
                    JOptionPane.showMessageDialog(this, "Approved " + txId + ". Stock decremented.");
                    refreshAll();
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot approve (must be Pending with available stock).");
                }
            });

            btnReject.addActionListener(e -> {
                int row = txTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select a pending transaction first.");
                    return;
                }
                String txId = txModel.getValueAt(row, 0).toString();
                if (manager.rejectRequest(txId)) {
                    JOptionPane.showMessageDialog(this, "Request rejected: " + txId);
                    refreshAll();
                } else {
                    JOptionPane.showMessageDialog(this, "Only pending requests can be rejected.");
                }
            });

            btnReturn.addActionListener(e -> {
                int row = txTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select an active transaction first.");
                    return;
                }
                String txId = txModel.getValueAt(row, 0).toString();
                String[] options = {"Good", "Damaged"};
                String cond = (String) JOptionPane.showInputDialog(this, "Select return condition:",
                        "Log Return", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
                if (cond != null && manager.processReturn(txId, cond)) {
                    JOptionPane.showMessageDialog(this, "Return logged for " + txId + ". Stock restored.");
                    refreshAll();
                } else if (cond != null) {
                    JOptionPane.showMessageDialog(this, "Only Active/Overdue transactions can be returned.");
                }
            });

            actions.add(btnApprove);
            actions.add(btnReject);
            actions.add(btnReturn);
            panel.add(actions, BorderLayout.SOUTH);
        }
        return panel;
    }

    private void refreshAll() {
        try {
        invModel.setRowCount(0);
        cmbEquipment.removeAllItems();
        for (Equipment eq : manager.getInventory()) {
            invModel.addRow(new Object[]{eq.getItemCode(), eq.getItemName(), eq.getCategory(), eq.getTotalQty(), eq.getAvailableQty()});
            cmbEquipment.addItem(eq);
        }

        txModel.setRowCount(0);
        for (BorrowTransaction tx : manager.getTransactions()) {
            txModel.addRow(new Object[]{
                tx.getTxId(), tx.getBorrowerName(), tx.getEquipment().getItemName(),
                tx.getBorrowDate(), tx.getDueDate(), tx.getStatus(), tx.getReturnCondition()
            });
        }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}