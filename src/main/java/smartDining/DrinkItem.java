package smartDining;

/**
 * @author Chiungyun
 */

public class DrinkItem extends MenuItem {
    private String cupSize; 

    public DrinkItem(String itemId, String name, double basePrice, String cupSize) {
        super(itemId, name, basePrice);
        this.cupSize = cupSize;
        this.customizations = "Size: " + cupSize;
    }

    @Override
    public double calculateItemTotal() {
        double sizeUpgradeCost = 0.0;
        // Large drinks cost $1.00 extra
        if (cupSize.equalsIgnoreCase("Large")) {
            sizeUpgradeCost = 1.0; 
        }
        return (getBasePrice() + sizeUpgradeCost) * quantity;
    }
    
    @Override
    public String toString() {
        return quantity + "x " + getName() + " [" + cupSize + "] - $" + String.format("%.2f", calculateItemTotal());
    }
}
