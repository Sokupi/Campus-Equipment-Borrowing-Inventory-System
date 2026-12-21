package equiptrack;

import java.time.LocalDate;

public class BorrowTransaction {
    // FIELDS
    private final String txId;
    private final String borrowerName;
    private final Equipment equipment; // References the actual equipment record
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private String status; // Pending, Active, Returned, Overdue
    private String returnCondition;

    // CONSTRUCTOR
    public BorrowTransaction(String txId, String borrowerName, Equipment equipment, LocalDate dueDate) {
        this.txId = txId;
        this.borrowerName = borrowerName;
        this.equipment = equipment;
        this.borrowDate = LocalDate.now(); // Gives the date NOW
        this.dueDate = dueDate;
        this.status = "Pending";
        this.returnCondition = "-";
    }

    // GETTERS
    public String getTxId() { 
        return txId; 
    }
    public String getBorrowerName() { 
        return borrowerName; 
    }
    public Equipment getEquipment() { 
        return equipment; 
    }
    public LocalDate getBorrowDate() { 
        return borrowDate; 
    }
    public LocalDate getDueDate() { 
        return dueDate; 
    }
    public String getReturnCondition() { 
        return returnCondition; 
    }

    /*
        Returns the status of the item being borrowed.

        @returns "overdue" if the item is being borrowed but the date is passed its due; returns false it's not borrowed at all or it's still within the due date.
    */
    public String getStatus() {
        if ("Active".equals(status) && LocalDate.now().isAfter(dueDate)) {
            return "Overdue";
        }

        return status;
    }

    // SETTERS
    public void setStatus(String status) { 
        this.status = status; 
    }
    public void setReturnCondition(String condition) { 
        this.returnCondition = condition; 
    }
}