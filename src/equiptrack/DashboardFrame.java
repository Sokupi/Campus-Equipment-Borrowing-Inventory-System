package equiptrack;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Main dashboard window for EquipTrack after login.
 * Acts as the view layer on top of {@link InventoryManager}: shows who is logged in,
 * lets users browse stock, submit borrow requests, and (for custodians/admins)
 * add equipment, approve pending loans, and log returns.
 */
public class DashboardFrame extends JFrame {
    // FIELDS: Account and session details
    private final InventoryManager manager; // Shared backend state (inventory + transactions)
    private final String username;          // Active user's display/login name
    private final String role;              // Controls role-gated panels ("Custodian/Admin" vs regular user)

    // FIELDS: GUI components (kept as fields so panels and refreshAll() can share them)
    private DefaultTableModel invModel;     // Backing data for the inventory JTable
    private DefaultTableModel txModel;      // Backing data for the transactions JTable
    private JComboBox<Equipment> cmbEquipment; // Dropdown of items in the Borrow tab
    private JTextField txtBorrower;         // Pre-filled with username, editable for borrowing
    private JSpinner spnDays;               // Borrow duration selector (1-14 days)
    private JTable txTable;                 // Kept as a field so action buttons can read selected rows

    /**
     * Builds the frame, wires the header and tabs, and loads initial table/combo data.
     *
     * @param manager  shared inventory and transaction manager
     * @param username logged-in username
     * @param role     user role string used for permission checks
     */
    public DashboardFrame(InventoryManager manager, String username, String role) {
        this.manager = manager;
        this.username = username;
        this.role = role;

        // WINDOW SETUP
        setTitle("EquipTrack Dashboard - " + username + " (" + role + ")");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Exiting dashboard closes the whole app
        setLocationRelativeTo(null);                  // Center on screen
        setLayout(new BorderLayout(8, 8));              // 8px gaps between NORTH (header) and CENTER (tabs)

        initHeader();
        initTabs();
        refreshAll(); // Initial sync so tables and dropdown aren't empty on first paint
    }

    /**
     * Creates the top navy bar with the app title, current user badge, and logout button.
     */
    private void initHeader() {
        // WINDOW (HEADER CONTAINER)
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 41, 66));
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        // LABEL (TITLE)
        JLabel lblTitle = new JLabel("EquipTrack — Campus Equipment Borrowing System");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));

        // LABEL AND BUTTON (RIGHT SIDE OF THE WINDOW)
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false); // Let the navy header background show through
        JLabel lblUser = new JLabel("Logged in: " + username + " [" + role + "]");
        lblUser.setForeground(new Color(226, 232, 240));
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose(); // Destroy this dashboard window before reopening login
            new LoginFrame(manager).setVisible(true);
        });
        right.add(lblUser);
        right.add(btnLogout);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    /**
     * Creates the three main workflow tabs inside the center of the frame.
     */
    private void initTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Equipment Inventory", createInventoryPanel());
        tabs.addTab("Borrow Equipment", createBorrowPanel());
        tabs.addTab("Transactions & Returns", createTransactionsPanel());
        add(tabs, BorderLayout.CENTER);
    }

    /**
     * Builds the inventory tab: a read-only stock table plus an add-item bar for custodians/admins.
     *
     * @return panel for the "Equipment Inventory" tab
     */
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // TABLE MODEL (0 initial rows; overridden to block direct cell edits)
        invModel = new DefaultTableModel(new String[]{"Item Code", "Item Name", "Category", "Total Qty", "Available Qty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(invModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER); // ScrollPane adds column headers + scrolling

        // ROLE GUARD: Only custodians/admins see the form to register new items
        if ("Custodian/Admin".equals(role)) {
            JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            addPanel.setBorder(BorderFactory.createTitledBorder("Add New Equipment (Custodian Only)"));
            JTextField txtCode = new JTextField(7);
            JTextField txtName = new JTextField(14);
            JTextField txtCat = new JTextField(10);
            JSpinner spnQty = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1)); // min 1, max 100, step 1
            JButton btnAdd = new JButton("Add Item");

            btnAdd.addActionListener(e -> {
                // Trim whitespace so accidental spaces don't break IDs or duplicate checks
                boolean ok = manager.addEquipment(txtCode.getText().trim(), txtName.getText().trim(),
                        txtCat.getText().trim(), (Integer) spnQty.getValue());
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Equipment added successfully.");
                    txtCode.setText(""); txtName.setText(""); txtCat.setText(""); // Clear inputs for next entry
                    refreshAll(); // Sync inventory table + borrow dropdown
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

    /**
     * Builds the borrow request form using a 2-column {@link GridBagLayout}.
     *
     * @return panel for the "Borrow Equipment" tab
     */
    private JPanel createBorrowPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL; // Stretch fields across their grid cell width

        txtBorrower = new JTextField(username, 20);
        cmbEquipment = new JComboBox<>(); // Populated in refreshAll()
        spnDays = new JSpinner(new SpinnerNumberModel(3, 1, 14, 1)); // Default 3 days, max 14
        JButton btnSubmit = new JButton("Submit Borrow Request");

        btnSubmit.addActionListener(e -> {
            Equipment selected = (Equipment) cmbEquipment.getSelectedItem();
            String borrower = txtBorrower.getText().trim();
            if (borrower.isEmpty() || selected == null) {
                JOptionPane.showMessageDialog(this, "Please enter borrower name and select an item.");
                return;
            }
            // Manager validates stock and creates a Pending ticket; returns null if unavailable
            String txId = manager.createBorrowRequest(borrower, selected, (Integer) spnDays.getValue());
            if (txId != null) {
                JOptionPane.showMessageDialog(this, "Request submitted! Ticket ID: " + txId + " (Status: Pending)");
                refreshAll();
            } else {
                JOptionPane.showMessageDialog(this, "Item is currently out of stock.", "Stock Guard", JOptionPane.WARNING_MESSAGE);
            }
        });

        // FORM ROWS (label in col 0, input in col 1)
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Borrower Name:"), gbc);
        gbc.gridx = 1; panel.add(txtBorrower, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Select Equipment:"), gbc);
        gbc.gridx = 1; panel.add(cmbEquipment, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Borrow Duration (Days):"), gbc);
        gbc.gridx = 1; panel.add(spnDays, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panel.add(btnSubmit, gbc);

        return panel;
    }

    /**
     * Builds the transactions table tab and custodian-only approval/return buttons.
     *
     * @return panel for the "Transactions & Returns" tab
     */
    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // TRANSACTION TABLE (read-only; Tx ID in column 0 is used as the lookup key)
        txModel = new DefaultTableModel(new String[]{"Tx ID", "Borrower", "Equipment", "Borrow Date", "Due Date", "Status", "Return Cond."}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        txTable = new JTable(txModel);
        panel.add(new JScrollPane(txTable), BorderLayout.CENTER);

        // ROLE GUARD: Approve and return actions are restricted to custodians/admins
        if ("Custodian/Admin".equals(role)) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnApprove = new JButton("Approve Selected Request");
            JButton btnReturn = new JButton("Log Return");

            btnApprove.addActionListener(e -> {
                int row = txTable.getSelectedRow(); // -1 means no row selected
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Select a pending transaction first.");
                    return;
                }
                String txId = txModel.getValueAt(row, 0).toString();
                if (manager.approveRequest(txId)) {
                    JOptionPane.showMessageDialog(this, "Approved " + txId + ". Stock decremented.");
                    refreshAll(); // Reflect new Active status and lower available stock
                } else {
                    JOptionPane.showMessageDialog(this, "Cannot approve (must be Pending with available stock).");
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
                // Returns null if the user cancels/closes the dialog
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
            actions.add(btnReturn);
            panel.add(actions, BorderLayout.SOUTH);
        }
        return panel;
    }

    /**
     * Rebuilds all UI collections from {@link InventoryManager} so tables and
     * the borrow dropdown stay in sync after mutations.
     */
    private void refreshAll() {
        // 1. Rebuild inventory table and combo box from scratch to avoid stale/duplicate entries
        invModel.setRowCount(0);
        cmbEquipment.removeAllItems();
        for (Equipment eq : manager.getInventory()) {
            invModel.addRow(new Object[]{eq.getItemCode(), eq.getItemName(), eq.getCategory(), eq.getTotalQty(), eq.getAvailableQty()});
            cmbEquipment.addItem(eq); // Relies on Equipment.toString() for readable dropdown text
        }

        // 2. Rebuild transaction history table
        txModel.setRowCount(0);
        for (BorrowTransaction tx : manager.getTransactions()) {
            txModel.addRow(new Object[]{
                tx.getTxId(),
                tx.getBorrowerName(),
                tx.getEquipment().getItemName(),
                tx.getBorrowDate() == null ? "-" : tx.getBorrowDate().toString(),
                tx.getDueDate() == null ? "-" : tx.getDueDate().toString(),
                tx.getStatus(),
                tx.getReturnCondition()
            });
        }
    }
}