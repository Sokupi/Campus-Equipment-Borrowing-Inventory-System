package equiptrack;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    // FIELDS
    private final InventoryManager manager;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;

    public LoginFrame(InventoryManager manager) {
        this.manager = manager;

        // WINDOW
        setTitle("EquipTrack - Login");
        setSize(380, 260);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // LABEL (BANNER)
        JLabel lblBanner = new JLabel("EquipTrack Login", SwingConstants.CENTER);
        lblBanner.setOpaque(true);
        lblBanner.setBackground(new Color(15, 41, 66));
        lblBanner.setForeground(Color.WHITE);
        lblBanner.setFont(new Font("Arial", Font.BOLD, 16));
        lblBanner.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        add(lblBanner, BorderLayout.NORTH);

        // LABEL AND TEXTFIELD (USERNAME)
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));
        form.add(new JLabel("Username / ID:"));
        txtUsername = new JTextField("Mark Castro");
        form.add(txtUsername);

        // LABEL AND PASSWORD FIELD (PASSWORD)
        form.add(new JLabel("Password:"));
        txtPassword = new JPasswordField("1234");
        form.add(txtPassword);

        // LABEL AND COMBO BOX (ROLE)
        form.add(new JLabel("Role:"));
        cmbRole = new JComboBox<>(new String[]{"Custodian/Admin", "Student/Borrower"});
        form.add(cmbRole);
        add(form, BorderLayout.CENTER);

        // BUTTON (LOGIN)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnLogin = new JButton("Login");
        btnLogin.addActionListener(e -> 
            handleLogin());
        btnPanel.add(btnLogin);
        add(btnPanel, BorderLayout.SOUTH);
    }

    /*
        Validates the login form inputs, closes the login window, and opens the main dashboard.
    */
    private void handleLogin() {
        // FIELDS: Username, Password and role
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();
        String role = (String) cmbRole.getSelectedItem();

        // CONDITION: Ensure both username and password fields are not empty
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, 
                "Please enter username and password.", 
                "Login Error", 
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }
        
        dispose();
        new DashboardFrame(manager, user, role).setVisible(true);
    }

    /*
        Runs the main program
    */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InventoryManager sharedManager = new InventoryManager();
            new LoginFrame(sharedManager).setVisible(true);
        });
    }
}