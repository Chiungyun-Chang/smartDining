package smartDining;

/**
 * @author Chiungyun
 */

public class Student {
    private String studentId;
    private double mealPlanBalance;

    public Student(String studentId, double initialBalance) {
        this.studentId = studentId;
        this.mealPlanBalance = initialBalance;
    }

    public boolean deductBalance(double amount) {
        if (amount <= 0) return false;

        if (mealPlanBalance >= amount) {
            mealPlanBalance -= amount;
            return true;
        }
        return false; // Insufficient funds
    }

    public double deductAllBalance() {
        if (mealPlanBalance <= 0) return 0;
        double deducted = mealPlanBalance;
        mealPlanBalance = 0;
        return deducted;
    }

    public double getBalance() {
        return mealPlanBalance;
    }
    
    public String getStudentId() {
        return studentId;
    }
}
