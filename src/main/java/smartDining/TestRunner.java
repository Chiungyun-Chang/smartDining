package smartDining;

public class TestRunner {
    public static void main(String[] args) {
        System.out.println("--- Starting Smart Dining System Test ---");

        // 1. Initialize a Student with a Meal Plan balance
        Student student = new Student("S12345678", 50.00);
        System.out.println("Logged in Student: " + student.getStudentId() + " | Balance: $" + String.format("%.2f", student.getBalance()));

        // 2. Initialize Menu Items using the new Subclasses (FoodItem & DrinkItem)
        FoodItem burger = new FoodItem("B101", "Classic Burger", 8.50);
        FoodItem taco = new FoodItem("T201", "Spicy Taco", 4.00);
        taco.setQuantity(2); // Buying 2 tacos
        taco.setCustomizations("Add Guacamole, No Onion"); // Triggers addon logic in FoodItem

        DrinkItem soda = new DrinkItem("D301", "Cola", 2.00, "Large"); // Size logic in DrinkItem

        // 3. CART MANAGEMENT (Add/Edit/Remove Requirements)
        Order order = new Order("ORD-9876");
        
        System.out.println("\n[Action] ADD Items to Cart...");
        order.addItem(burger);
        order.addItem(taco);
        order.addItem(soda);
        
        System.out.println("\n--- Initial Cart --- ");
        for(MenuItem item : order.getCartItems()) {
            System.out.println(item.toString());
        }

        // Test Edit Item Quantity Requirement
        System.out.println("\n[Action] EDITING Burger quantity to 2...");
        order.editItemQuantity("B101", 2);
        
        // Test Remove Item Requirement
        System.out.println("[Action] REMOVING Soda from Cart...");
        order.removeItem("D301");
        
        System.out.println("\n--- Final Cart Before Checkout --- ");
        for(MenuItem item : order.getCartItems()) {
            System.out.println(item.toString());
        }

        System.out.println("\n--- Proceeding to Checkout ---");
        double grandTotal = order.calculateGrandTotal();
        
        // 4. PROCESS PAYMENT using the inherited Payment mechanisms
        // Here we can use MealPlanPayment
        Payment payment = new MealPlanPayment(grandTotal);
        boolean success = payment.processTransaction(student);

        if (success) {
            order.setStatus("Paid - Preparing");
            System.out.println("\n--- Payment Successful ---");
            
            // Generate Receipt Requirement
            System.out.println(order.generateReceipt(student));
            
            System.out.println("FOH Kiosk displays: Order sent to kitchen! Pickup No: " + order.getPickupNo());
            
            // Fire up the Static Screen for illustration purposes
            System.out.println("Launching the GUI for Static Pickup Monitor...");
            StaticStatusScreen.display();
        } else {
            System.out.println("\nPayment Failed. Order is pending credit card checkout.");
        }
    }
}
