package equiptrack;

public class Equipment {
    private final String itemCode;
    private final String itemName;
    private final String category;
    private int totalQty;
    private int availableQty;

    public Equipment(String itemCode, String itemName, String category, int totalQty) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.category = category;
        this.totalQty = Math.max(0, totalQty);
        this.availableQty = this.totalQty;
    }

    public String getItemCode() { return itemCode; }
    public String getItemName() { return itemName; }
    public String getCategory() { return category; }
    public int getTotalQty() { return totalQty; }
    public int getAvailableQty() { return availableQty; }

    public boolean decrementStock() {
        if (availableQty > 0) {
            availableQty--;
            return true;
        }
        return false;
    }

    public void incrementStock() {
        if (availableQty < totalQty) {
            availableQty++;
        }
    }

    @Override
    public String toString() {
        return itemCode + " - " + itemName + " (Avail: " + availableQty + "/" + totalQty + ")";
    }
}