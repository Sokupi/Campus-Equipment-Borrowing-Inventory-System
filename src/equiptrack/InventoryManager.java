package equiptrack;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryManager {

    public String authenticate(String username, String password) {
        String sql = "SELECT role FROM users WHERE username=? AND password_hash=? AND is_active=1";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("role") : null;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not log in. Check the database connection and schema. " + ex.getMessage(), ex);
        }
    }

    public List<Equipment> getInventory() {
        List<Equipment> items = new ArrayList<>();
        String sql = "SELECT item_code,item_name,category,total_qty,available_qty,maintenance_qty FROM equipment ORDER BY item_name";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new Equipment(rs.getString("item_code"), rs.getString("item_name"),
                    rs.getString("category"), rs.getInt("total_qty"),
                    rs.getInt("available_qty"), rs.getInt("maintenance_qty")));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load inventory: " + ex.getMessage(), ex);
        }
        return Collections.unmodifiableList(items);
    }

    public List<BorrowTransaction> getTransactions() {
        List<BorrowTransaction> transactions = new ArrayList<>();
        String sql = "SELECT b.tx_id,u.full_name,e.item_code,e.item_name,e.category,e.total_qty,e.available_qty,e.maintenance_qty," +
            "b.borrow_date,b.due_date,b.status,COALESCE(r.item_condition,'-') AS item_condition " +
            "FROM borrow_transactions b JOIN users u ON b.user_id=u.user_id " +
            "JOIN equipment e ON b.equipment_id=e.equipment_id LEFT JOIN return_logs r ON b.tx_id=r.tx_id ORDER BY b.created_at DESC";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Equipment eq = new Equipment(rs.getString("item_code"), rs.getString("item_name"),
                    rs.getString("category"), rs.getInt("total_qty"),
                    rs.getInt("available_qty"), rs.getInt("maintenance_qty"));
                transactions.add(new BorrowTransaction(rs.getString("tx_id"), rs.getString("full_name"),
                    eq, rs.getDate("borrow_date").toLocalDate(), rs.getDate("due_date").toLocalDate(),
                    rs.getString("status"), rs.getString("item_condition")));
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not load transactions: " + ex.getMessage(), ex);
        }
        return Collections.unmodifiableList(transactions);
    }

    public boolean addEquipment(String code, String name, String category, int qty) {
        if (code == null || name == null || category == null || code.trim().isEmpty()
                || name.trim().isEmpty() || category.trim().isEmpty() || qty <= 0) return false;
        String sql = "INSERT INTO equipment(item_code,item_name,category,total_qty,available_qty,maintenance_qty) VALUES(?,?,?,?,?,0)";
        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            ps.setString(2, name.trim());
            ps.setString(3, category.trim());
            ps.setInt(4, qty);
            ps.setInt(5, qty);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return false;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not add equipment: " + ex.getMessage(), ex);
        }
    }

    public String createBorrowRequest(String borrowerUsername, Equipment equipment, int days) {
        if (equipment == null || days < 1 || days > 14) return null;
        String txId = "EQP-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-" + String.format("%05d", System.currentTimeMillis() % 100000);
        String findUser = "SELECT user_id FROM users WHERE username=? AND is_active=1";
        String findEquipment = "SELECT equipment_id,available_qty FROM equipment WHERE item_code=?";
        String insert = "INSERT INTO borrow_transactions(tx_id,user_id,equipment_id,borrow_date,due_date,status) VALUES(?,?,?,?,?,'Pending')";
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            int userId, equipmentId;
            try (PreparedStatement ps = con.prepareStatement(findUser)) {
                ps.setString(1, borrowerUsername);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return null; }
                    userId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(findEquipment)) {
                ps.setString(1, equipment.getItemCode());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getInt("available_qty") < 1) { con.rollback(); return null; }
                    equipmentId = rs.getInt("equipment_id");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setString(1, txId);
                ps.setInt(2, userId);
                ps.setInt(3, equipmentId);
                ps.setDate(4, Date.valueOf(LocalDate.now()));
                ps.setDate(5, Date.valueOf(LocalDate.now().plusDays(days)));
                ps.executeUpdate();
            }
            con.commit();
            return txId;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not submit borrow request: " + ex.getMessage(), ex);
        }
    }

    public boolean approveRequest(String txId) {
        String select = "SELECT equipment_id FROM borrow_transactions WHERE tx_id=? AND status='Pending' FOR UPDATE";
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            int equipmentId;
            try (PreparedStatement ps = con.prepareStatement(select)) {
                ps.setString(1, txId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    equipmentId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE equipment SET available_qty=available_qty-1 WHERE equipment_id=? AND available_qty>0")) {
                ps.setInt(1, equipmentId);
                if (ps.executeUpdate() != 1) { con.rollback(); return false; }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE borrow_transactions SET status='Active' WHERE tx_id=? AND status='Pending'")) {
                ps.setString(1, txId);
                if (ps.executeUpdate() != 1) { con.rollback(); return false; }
            }
            con.commit();
            return true;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not approve request: " + ex.getMessage(), ex);
        }
    }

    public boolean rejectRequest(String txId) {
        String sql = "UPDATE borrow_transactions SET status='Rejected' WHERE tx_id=? AND status='Pending'";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txId);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not reject request: " + ex.getMessage(), ex);
        }
    }

    public boolean processReturn(String txId, String condition) {
        if (!"Good".equals(condition) && !"Damaged".equals(condition)) return false;
        String select = "SELECT equipment_id FROM borrow_transactions WHERE tx_id=? AND status IN ('Active','Overdue')";
        try (Connection con = Database.getConnection()) {
            con.setAutoCommit(false);
            int equipmentId;
            try (PreparedStatement ps = con.prepareStatement(select)) {
                ps.setString(1, txId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    equipmentId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO return_logs(tx_id,return_date,item_condition,remarks) VALUES(?,CURRENT_DATE,?,?)")) {
                ps.setString(1, txId);
                ps.setString(2, condition);
                ps.setString(3, "Recorded by custodian");
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE borrow_transactions SET status='Returned' WHERE tx_id=?")) {
                ps.setString(1, txId);
                ps.executeUpdate();
            }
            String stockSql = "Damaged".equals(condition)
                    ? "UPDATE equipment SET maintenance_qty=maintenance_qty+1 WHERE equipment_id=?"
                    : "UPDATE equipment SET available_qty=available_qty+1 WHERE equipment_id=?";
            try (PreparedStatement ps = con.prepareStatement(stockSql)) {
                ps.setInt(1, equipmentId);
                ps.executeUpdate();
            }
            if ("Damaged".equals(condition)) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO maintenance_logs(equipment_id,reported_by,issue_description,quantity_affected,maintenance_status) " +
                        "SELECT equipment_id,1,'Damaged during return',1,'Pending' FROM equipment WHERE equipment_id=?")) {
                    ps.setInt(1, equipmentId);
                    ps.executeUpdate();
                }
            }
            con.commit();
            return true;
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not process return: " + ex.getMessage(), ex);
        }
    }
}
