package smartDining;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KitchenGUI extends JFrame {
    private JTable incomingOrdersTable;
    private DefaultTableModel tableModel;

    public KitchenGUI() {
        super("Back of House - Kitchen Processing");
        setSize(500, 400);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Incoming Orders", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(header, BorderLayout.NORTH);

        String[] columns = {"Order No", "Items to Prepare", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        incomingOrdersTable = new JTable(tableModel);
        incomingOrdersTable.setRowHeight(30);
        add(new JScrollPane(incomingOrdersTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton markReadyBtn = new JButton("Mark 'Ready for Pickup'");
        markReadyBtn.setBackground(new Color(135, 206, 235));
        markReadyBtn.addActionListener(e -> markSelectedReady());
        
        JButton removeBtn = new JButton("Order Clicked/Picked Up");
        removeBtn.setBackground(new Color(255, 182, 193));
        removeBtn.addActionListener(e -> removeSelectedOrder());

        buttonPanel.add(markReadyBtn);
        buttonPanel.add(removeBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        OrderManager.addUpdateListener(this::refreshTable);
        refreshTable();
    }

    private void markSelectedReady() {
        int row = incomingOrdersTable.getSelectedRow();
        if (row != -1) {
            String orderNo = (String) tableModel.getValueAt(row, 0);
            Order order = findOrderByOrderNo(orderNo);
            if (order != null) {
                OrderManager.updateOrderStatus(order, "Ready for Pickup");
            }
        }
    }

    private void removeSelectedOrder() {
        int row = incomingOrdersTable.getSelectedRow();
        if (row != -1) {
            String orderNo = (String) tableModel.getValueAt(row, 0);
            Order order = findOrderByOrderNo(orderNo);
            if (order != null) {
                OrderManager.updateOrderStatus(order, "Completed");
            }
        }
    }

    private Order findOrderByOrderNo(String orderNo) {
        for (Order o : OrderManager.getActiveOrders()) {
            if (o.getOrderNo().equals(orderNo)) return o;
        }
        return null;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Order> active = OrderManager.getActiveOrders();
        for (Order order : active) {
            if (!order.getStatus().equals("Completed")) {
                int itemCount = 0;
                for (MenuItem item : order.getCartItems()) itemCount += item.getQuantity();
                
                tableModel.addRow(new Object[]{
                    order.getOrderNo(),
                    itemCount + " items",
                    order.getStatus()
                });
            }
        }
    }
}
