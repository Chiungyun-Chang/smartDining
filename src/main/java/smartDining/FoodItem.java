package smartDining;

/**
 * @author Chiungyun
 */

public class FoodItem extends MenuItem {
    
    public FoodItem(String itemId, String name, double basePrice) {
        super(itemId, name, basePrice);
    }

    @Override
    public double calculateItemTotal() {
        double addonCost = 0.0;
        // Example custom logic: Guacamole costs extra $2.00
        if (customizations != null && customizations.toLowerCase().contains("guacamole")) {
            addonCost += 2.0; 
        }
        return (getBasePrice() + addonCost) * quantity;
    }
}
