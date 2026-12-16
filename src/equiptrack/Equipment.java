package equiptrack;

public class Equipment {
    private final String itemCode;
    private final String itemName;
    private final String category;
    private int totalQty;
    private int availableQty;
    private int maintenanceQty;

    public Equipment(String itemCode, String itemName, String category, int totalQty) {
        this(itemCode, itemName, category, totalQty, totalQty, 0);
    }

    public Equipment(String itemCode, String itemName, String category,
                     int totalQty, int availableQty, int maintenanceQty) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.category = category;
        this.totalQty = totalQty;
        this.availableQty = availableQty;
        this.maintenanceQty = maintenanceQty;
    }

    public String getItemCode() { return itemCode; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getTotalQty() { return totalQty; }
    public int getAvailableQty() { return availableQty; }
    public int getMaintenanceQty() { return maintenanceQty; }

    public boolean decrementStock() {
        if (availableQty <= 0) return false;
        availableQty--;
        return true;
    }

    public void incrementStock() {
        if (availableQty < totalQty - maintenanceQty) availableQty++;
    }

    @Override
    public String toString() {
        return itemCode + " - " + itemName + " (Available: " + availableQty + "/" + totalQty + ")";
    }
}
