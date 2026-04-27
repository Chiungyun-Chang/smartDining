package smartDining;

import java.util.ArrayList;
import java.util.List;

public class OrderManager {
    private static final List<Order> activeOrders = new ArrayList<>();
    private static final List<Runnable> listeners = new ArrayList<>();

    public interface OrderUpdateListener {
        void onOrdersUpdated();
    }
    
    public static void addOrder(Order order) {
        activeOrders.add(order);
        notifyListeners();
    }
    
    public static void updateOrderStatus(Order order, String newStatus) {
        order.setStatus(newStatus);
        notifyListeners();
    }
    
    public static List<Order> getActiveOrders() {
        return activeOrders;
    }
    
    public static void addUpdateListener(Runnable listener) {
        listeners.add(listener);
    }
    
    private static void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
