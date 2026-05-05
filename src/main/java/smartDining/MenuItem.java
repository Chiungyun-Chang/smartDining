package smartDining;

/**
 * @author Chiungyun
 */

public abstract class MenuItem {
    private String itemId;
    private String name;
    private double basePrice;
    protected int quantity;
    protected String customizations;

    // Removed stationCode as per requirement
    public MenuItem(String itemId, String name, double basePrice) {
        this.itemId = itemId;
        this.name = name;
        this.basePrice = basePrice;
        this.quantity = 1;
        this.customizations = ""; 
    }

    public void setQuantity(int qty) {
        this.quantity = Math.max(qty, 0);
    }
    
    public void setCustomizations(String mods) {
        this.customizations = mods;
    }

    // Abstract method to enforce specific price calculation in child implementations
    public abstract double calculateItemTotal();

    public String getItemId() { return itemId; }
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }
    public int getQuantity() { return quantity; }
    public String getCustomizations() { return customizations; }

    @Override
    public String toString() {
        return quantity + "x " + name + " (" + customizations + ") - $" + String.format("%.2f", calculateItemTotal());
    }
}
