package smartDining;

/**
 * @author Chiungyun
 */

public class MealPlanPayment extends Payment {
    
    public MealPlanPayment(double amount) {
        super(amount);
    }

    @Override
    public boolean processTransaction(Student student) {
        System.out.println(">> Processing Meal Plan via Student ID: " + student.getStudentId());
        if (student.deductBalance(amount)) {
            this.isSuccess = true;
            System.out.println("   [SUCCESS] Transaction Approved. Remaining Balance: $" + String.format("%.2f", student.getBalance()));
        } else {
            this.isSuccess = false;
            System.out.println("   [DECLINED] Insufficient Meal Plan Balance.");
        }
        return this.isSuccess;
    }
}
