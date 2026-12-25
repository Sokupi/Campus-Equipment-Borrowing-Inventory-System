package equiptrack;

import java.time.LocalDate;

public class BorrowTransaction {
    // FIELDS
    private final String txId;
    private final String borrowerName;
    private final Equipment equipment; // References the actual equipment record

    private final LocalDate requestDate;
    private final int durationDays;

    private LocalDate borrowDate;
    private LocalDate dueDate;

    private String status; // Pending, Active, Returned, Overdue
    private String returnCondition;

    // CONSTRUCTOR
    public BorrowTransaction(String txId, String borrowerName, Equipment equipment, int durationDays) {
        this.txId = txId;
        this.borrowerName = borrowerName;
        this.equipment = equipment;
        this.durationDays = durationDays;

        this.requestDate = LocalDate.now(); // Gives the date NOW
        this.borrowDate = null;
        this.dueDate = null;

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
    public LocalDate getRequestDate() {
        return requestDate;
    }
    public int getDurationDays() {
        return durationDays;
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
        // CONDITION: Checks if the active request is within the due date
        if ("Active".equals(status) && dueDate != null && LocalDate.now().isAfter(dueDate)) {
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

    /**
     * Starts the loan if its current status is "Pending".
     * Sets the borrow date to today, calculates the due date based on the loan duration, and updates the status to "Active".
     *
     * @return {@code true} if the loan was successfully started; {@code false} if the status was not "Pending"
     */
    public void startLoan() {
        // CONDITION: Checks if the request is on pending
        if (!"Pending".equals(status)) {
            return;
        }

        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(durationDays);
        this.status = "Active";
    }
}