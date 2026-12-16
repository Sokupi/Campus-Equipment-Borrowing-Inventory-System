package equiptrack;

import java.time.LocalDate;

public class BorrowTransaction {
    private final String txId;
    private final String borrowerName;
    private final Equipment equipment;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private String status;
    private String returnCondition;

    public BorrowTransaction(String txId, String borrowerName, Equipment equipment,
                             LocalDate borrowDate, LocalDate dueDate, String status,
                             String returnCondition) {
        this.txId = txId;
        this.borrowerName = borrowerName;
        this.equipment = equipment;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = status;
        this.returnCondition = returnCondition;
    }

    public String getTxId() { return txId; }
    public String getBorrowerName() { return borrowerName; }
    public Equipment getEquipment() { return equipment; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public String getReturnCondition() { return returnCondition; }

    public String getStatus() {
        if ("Active".equals(status) && LocalDate.now().isAfter(dueDate)) return "Overdue";
        return status;
    }

    public void setStatus(String status) { this.status = status; }
    public void setReturnCondition(String condition) { this.returnCondition = condition; }
}
