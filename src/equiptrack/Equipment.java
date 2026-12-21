package equiptrack;

public class Equipment {
    // FIELDS
    private final String itemCode; // Unique equipment identifier
    private final String itemName; // Equipment's name
    private final String category; // Equipment classification
    private int totalQty; // Total number of units owned
    private int availableQty; // Number of units currently available

    // CONSTRUCTOR
    public Equipment(String itemCode, String itemName, String category, int totalQty) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.category = category;
        this.totalQty = Math.max(0, totalQty); // Make sures there's no zero quantity
        this.availableQty = this.totalQty;
    }

    // GETTERS
    public String getItemCode() { 
        return itemCode; 
    }
    public String getItemName() { 
        return itemName; 
    }
    public String getCategory() { 
        return category; 
    }
    public int getTotalQty() { 
        return totalQty; 
    }
    public int getAvailableQty() { 
        return availableQty; 
    }

    /*
        Subtracts one item from the inventory.

        @return true if there's still an item in inventory; returns false if it's empty.
    */
    public boolean decrementStock() {
        if (availableQty > 0) { // Checks if there's at least one item left in stock
            availableQty--;
            return true;
        }

        return false;
    }

    /*
        Increments stock per call.

        @return true if inventory is not full; false if the inventory is full
    */
    public void incrementStock() {
        if (availableQty < totalQty) { // Checks if the inventory is not full
            availableQty++;
        }
    }

    /*
        Formats the result.
    */
    @Override
    public String toString() {
        return itemCode + " - " + itemName + " (Avail: " + availableQty + "/" + totalQty + ")";
    }
}