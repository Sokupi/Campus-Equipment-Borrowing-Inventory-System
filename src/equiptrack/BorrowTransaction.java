package equiptrack;

import java.time.LocalDate;

public class BorrowTransaction {
    private final String txId;
    private final String borrowerName;
    private final Equipment equipment;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private String status; // Pending, Active, Returned, Overdue
    private String returnCondition;

    public BorrowTransaction(String txId, String borrowerName, Equipment equipment, LocalDate dueDate) {
        this.txId = txId;
        this.borrowerName = borrowerName;
        this.equipment = equipment;
        this.borrowDate = LocalDate.now();
        this.dueDate = dueDate;
        this.status = "Pending";
        this.returnCondition = "-";
    }

    public String getTxId() { return txId; }
    public String getBorrowerName() { return borrowerName; }
    public Equipment getEquipment() { return equipment; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public String getReturnCondition() { return returnCondition; }

    public String getStatus() {
        if ("Active".equals(status) && LocalDate.now().isAfter(dueDate)) {
            return "Overdue";
        }
        return status;
    }

    public void setStatus(String status) { this.status = status; }
    public void setReturnCondition(String condition) { this.returnCondition = condition; }
}