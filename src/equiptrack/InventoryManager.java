package equiptrack;

// IMPORTS
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InventoryManager {
    // FIELDS
    private final List<Equipment> inventory = new ArrayList<>();
    private final List<BorrowTransaction> transactions = new ArrayList<>();
    private int txCounter = 1;

    // CONSTUCTOR CALL (NEW EQUIPMENTS)
    public InventoryManager() {
        // Seed sample campus equipment
        inventory.add(new Equipment("AV-101", "Epson HDMI Projector", "Audio-Visual", 4));
        inventory.add(new Equipment("AV-102", "Canon EOS DSLR Camera", "Photography", 2));
        inventory.add(new Equipment("LAB-201", "Arduino Uno Starter Kit", "Electronics", 6));
        inventory.add(new Equipment("NET-301", "USB-C to HDMI Adapter", "Accessories", 10));
    }

    // GETTER
    public List<Equipment> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public List<BorrowTransaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /*
        Adds equipment to the inventory if the details are valid and not a duplicate.

        @param code     Unique identifier of the equipment
        @param name     Name of the equipment
        @param category Type of equipment
        @param qty      Number of units (must be greater than 0)

        @return true if the equipment was successfully added; false if details are invalid missing or a duplicate code already exists
     */

    public boolean addEquipment(String code, String name, String category, int qty) {
        // CONDITION: Validate required fields and positive quantity
        if (code.isEmpty() || name.isEmpty() || qty <= 0) 
            return false;

         // ITERATION: Check existing items in inventory
        for (Equipment eq : inventory) {
             // CONDITION: Reject if item code already exists
            if (eq.getItemCode().equalsIgnoreCase(code)) 
                return false;
        }

        inventory.add(new Equipment(code.toUpperCase(), name, category, qty));

        return true;
    }

    /*
        Validates equipment availability, generates a unique transaction ID, and records a new borrow request

        @param borrowerName     Name of the borrower
        @param equipment        Equipment being borrowed
        @param days             Days of equipment being borrowed

        @return Generated transaction ID if successful; null if the equipment is invalid or out of stock
    */
    public String createBorrowRequest(String borrowerName, Equipment equipment, int days) {
        // CONDITION: Validate borrower name, equipment availability, and loan duration (1–14 days)
        if (borrowerName == null || borrowerName.trim().isEmpty() || equipment == null || equipment.getAvailableQty() <= 0 || days < 1 || days > 14) {
            return null;
        }
        
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")); // Grabs today's date and formats it
        String txId = String.format("EQP-%s-%03d", datePart, txCounter++); // Formats the ID
        BorrowTransaction tx = new BorrowTransaction(txId, borrowerName.trim(), equipment, days);

        transactions.add(tx);
        return txId;
    }

    /*
        Checks the pending requests and approves them.

        @param txtID    Unique identifier of the transaction
        
        @return true if the pending request was found and approved; false if the transaction was not found, is not pending, or the equipment is out of stock
    */
    public boolean approveRequest(String txId) {
        // ITERATION: Checks every transaction requests
        for (BorrowTransaction tx : transactions) {
            // CONDITION: Check if transaction ID matches and status is Pending 
            if (tx.getTxId().equals(txId) && "Pending".equals(tx.getStatus())) {
                // CONDITION: Attempt to reduce available stock by 1 before activating
                if (tx.getEquipment().decrementStock()) {
                    tx.startLoan();
                    return true;
                }
            }
        }
        return false;
    }

    /*
        Processes the return of borrowed equipment by updating the transaction status, recording its condition, and restoring available stock.

        @param txId         Unique identifier of the borrow transaction being returned
        @param condition    Condition of the equipment being returned

        @return true if an active or overdue transaction was found and processed; false if the transaction was not found or cannot be returned
    */
    public boolean processReturn(String txId, String condition) {
        // CONDITION: Only allows equipments that are good
        if (!"Good".equals(condition) && !"Damaged".equals(condition)) {
            return false;
        }

        // ITERATION: Search through all recorded transactions
        for (BorrowTransaction tx : transactions) {
            String st = tx.getStatus();

            // CONDITION: Check if transaction ID matches and status is Active or Overdue
            if (tx.getTxId().equals(txId) && ("Active".equals(st) || "Overdue".equals(st))) {
                tx.setStatus("Returned");
                tx.setReturnCondition(condition);
                
                // CONDITION: Checks if the equipment is in good condition.
                if ("Good".equals(condition)) {
                    tx.getEquipment().incrementStock();
                }

                return true;
            }
        }
        return false;
    }
}