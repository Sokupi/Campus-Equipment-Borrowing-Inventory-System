package equiptrack;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final InventoryManager manager;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginFrame(InventoryManager manager) {
        this.manager = manager;
        setTitle("EquipTrack - Login");
        setSize(390, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel banner = new JLabel("EquipTrack Login", SwingConstants.CENTER);
        banner.setOpaque(true);
        banner.setBackground(new Color(15, 41, 66));
        banner.setForeground(Color.WHITE);
        banner.setFont(new Font("Arial", Font.BOLD, 18));
        banner.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        add(banner, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 12, 24));
        form.add(new JLabel("Username:"));
        txtUsername = new JTextField();
        form.add(txtUsername);
        form.add(new JLabel("Password:"));
        txtPassword = new JPasswordField();
        form.add(txtPassword);
        add(form, BorderLayout.CENTER);

        JButton login = new JButton("Login");
        login.addActionListener(e -> handleLogin());
        JPanel bottom = new JPanel();
        bottom.add(login);
        add(bottom, BorderLayout.SOUTH);
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your username and password.");
            return;
        }
        try {
            String role = manager.authenticate(username, password);
            if (role == null) {
                JOptionPane.showMessageDialog(this, "Incorrect username or password.", "Login failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            dispose();
            new DashboardFrame(manager, username, role).setVisible(true);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame(new InventoryManager()).setVisible(true));
    }
}
