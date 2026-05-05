package smartDining;

/**
 * @author Chiungyun
 */

public abstract class Payment {
    protected double amount;
    protected boolean isSuccess;

    public Payment(double amount) {
        this.amount = amount;
        this.isSuccess = false;
    }

    // Abstract method to be implemented by child classes
    public abstract boolean processTransaction(Student student);
}
