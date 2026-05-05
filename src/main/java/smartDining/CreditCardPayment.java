package smartDining;

/**
 * @author Chiungyun
 */

public class CreditCardPayment extends Payment {
    
    public CreditCardPayment(double amount) {
        super(amount);
    }

    @Override
    public boolean processTransaction(Student student) {
        System.out.println(">> Processing Credit Card payment...");
        System.out.println("   Contacting Bank... Approved.");
        this.isSuccess = true;
        return true;
    }
}
