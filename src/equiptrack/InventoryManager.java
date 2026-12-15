package equiptrack;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryManager {
    private final List<Equipment> inventory = new ArrayList<>();
    private final List<BorrowTransaction> transactions = new ArrayList<>();
    private int txCounter = 1;

    public InventoryManager() {
        // Seed sample campus equipment
        inventory.add(new Equipment("AV-101", "Epson HDMI Projector", "Audio-Visual", 4));
        inventory.add(new Equipment("AV-102", "Canon EOS DSLR Camera", "Photography", 2));
        inventory.add(new Equipment("LAB-201", "Arduino Uno Starter Kit", "Electronics", 6));
        inventory.add(new Equipment("NET-301", "USB-C to HDMI Adapter", "Accessories", 10));
    }

    public List<Equipment> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public List<BorrowTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public boolean addEquipment(String code, String name, String category, int qty) {
        if (code.isEmpty() || name.isEmpty() || qty <= 0) return false;
        for (Equipment eq : inventory) {
            if (eq.getItemCode().equalsIgnoreCase(code)) return false;
        }
        inventory.add(new Equipment(code.toUpperCase(), name, category, qty));
        return true;
    }

    public String createBorrowRequest(String borrowerName, Equipment equipment, int days) {
        if (equipment == null || equipment.getAvailableQty() <= 0) {
            return null;
        }
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String txId = String.format("EQP-%s-%03d", datePart, txCounter++);
        BorrowTransaction tx = new BorrowTransaction(txId, borrowerName, equipment, LocalDate.now().plusDays(days));
        transactions.add(tx);
        return txId;
    }

    public boolean approveRequest(String txId) {
        for (BorrowTransaction tx : transactions) {
            if (tx.getTxId().equals(txId) && "Pending".equals(tx.getStatus())) {
                if (tx.getEquipment().decrementStock()) {
                    tx.setStatus("Active");
                    return true;
                }
            }
        }
        return false;
    }

    public boolean processReturn(String txId, String condition) {
        for (BorrowTransaction tx : transactions) {
            String st = tx.getStatus();
            if (tx.getTxId().equals(txId) && ("Active".equals(st) || "Overdue".equals(st))) {
                tx.setStatus("Returned");
                tx.setReturnCondition(condition);
                tx.getEquipment().incrementStock();
                return true;
            }
        }
        return false;
    }
}