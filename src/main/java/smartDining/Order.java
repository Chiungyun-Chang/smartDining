package smartDining;

import java.util.ArrayList;
import java.util.Random;

public class Order {
    private String orderNo;
    private String pickupNo;
    private ArrayList<MenuItem> cartItems;
    private String status;

    public Order(String orderNo) {
        this.orderNo = orderNo;
        this.cartItems = new ArrayList<>();
        this.status = "New";
        // Generate random 4-digit pickup number
        this.pickupNo = String.format("%04d", new Random().nextInt(10000));
    }

    public void addItem(MenuItem item) {
        cartItems.add(item);
    }

    public void removeItem(String itemId) {
        cartItems.removeIf(item -> item.getItemId().equals(itemId));
    }

    public void editItemQuantity(String itemId, int newQty) {
        for (MenuItem item : cartItems) {
            if (item.getItemId().equals(itemId)) {
                item.setQuantity(newQty);
                break;
            }
        }
    }

    public double calculateGrandTotal() {
        double total = 0.0;
        for (MenuItem item : cartItems) {
            total += item.calculateItemTotal();
        }
        return total;
    }

    public String generateReceipt(Student student) {
        StringBuilder sb = new StringBuilder();

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.format.DateTimeFormatter dateFmt = java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy");
        java.time.format.DateTimeFormatter timeFmt = java.time.format.DateTimeFormatter.ofPattern("h:mm a");

        double originalBalance = student.getBalance() + calculateGrandTotal();
        boolean isGuest = student.getStudentId().equals("GUEST");
        String tax = isGuest ? "5%" : "0%";
        String taxNote = isGuest ? "(5% Applied)" : "(Tax-Free for Students)";
        String customerType = isGuest ? "Guest (Credit Card)" : "Student (ID Tapped/Scanned)";
        String paymentMethod = isGuest ? "Credit Card" : "Meal Plan";

        sb.append("<html><body style='font-family: Arial, sans-serif; width: 360px; margin: 0 auto; background: #fff; padding: 10px;'>");

        // LOGO
        sb.append("<div style='text-align: center; padding: 10px 0 5px 0;'>");
        sb.append("<img src='" + new java.io.File("images/LOGO.png").toURI().toString() + "' width='180' height='auto' style='margin-bottom: 4px;'/>");
        sb.append("</div>");
        sb.append("<hr style='border: none; border-top: 2px solid #1a3a6b; margin: 8px 0;'>");

        // ORDER NUMBER
        sb.append("<div style='text-align: center; margin: 6px 0;'>");
        sb.append("<span style='font-style: italic; font-weight: bold; font-size: 13px;'>Order Number: " + orderNo + "</span>");
        sb.append("</div>");
        sb.append("<hr style='border: none; border-top: 2px solid #1a3a6b; margin: 8px 0;'>");

        // DATE / TIME
        sb.append("<table width='100%' style='font-size: 12px; margin-bottom: 4px;'><tr>");
        sb.append("<td>Date: " + now.format(dateFmt) + "</td>");
        sb.append("<td align='right'>Time: " + now.format(timeFmt) + "</td>");
        sb.append("</tr></table>");
        sb.append("<p style='font-size: 12px; margin: 3px 0; font-style: italic;'>Customer Type: " + customerType + "</p>");
        sb.append("<p style='font-size: 12px; margin: 3px 0;'>Meal Plan Balance Before Purchase: <b>$" + String.format("%.2f", originalBalance) + "</b></p>");

        // ITEMS TABLE
        sb.append("<table width='100%' style='font-size: 12px; border-collapse: collapse; margin-top: 10px;'>");
        sb.append("<tr style='border-bottom: 2px solid #1a3a6b; border-top: 2px solid #1a3a6b;'>");
        sb.append("<th align='left' style='padding: 4px 0;'>Items</th>");
        sb.append("<th align='right' style='padding: 4px 0;'>Price</th>");
        sb.append("</tr>");
        for (MenuItem item : cartItems) {
            String itemName = (item.getQuantity() > 1 ? item.getQuantity() + "x " : "") + item.getName();
            String priceStr = "$" + String.format("%.2f", item.calculateItemTotal());
            int dotCount = Math.max(2, 42 - itemName.length() - priceStr.length());
            String dots = " " + ".".repeat(dotCount) + " ";
            sb.append("<tr><td colspan='2' style='padding: 4px 0; font-family: monospace;'>");
            sb.append(itemName + dots + "<b>" + priceStr + "</b>");
            sb.append("</td></tr>");
            if (item.getCustomizations() != null && !item.getCustomizations().isEmpty() && !item.getCustomizations().startsWith("Size: Standard")) {
                sb.append("<tr><td colspan='2' style='font-size: 10px; color: #555; padding: 0 0 2px 8px;'>- " + item.getCustomizations() + "</td></tr>");
            }
        }
        String subtotalStr = "$" + String.format("%.2f", calculateGrandTotal());
        int dotCount2 = Math.max(2, 42 - "Subtotal:".length() - subtotalStr.length());
        sb.append("<tr><td colspan='2' style='padding: 5px 0 4px 0; border-top: 1px solid #ccc; font-family: monospace;'>");
        sb.append("<b>Subtotal: " + ".".repeat(dotCount2) + " " + subtotalStr + "</b>");
        sb.append("</td></tr>");
        sb.append("</table>");

        // PAYMENT INFO
        sb.append("<p style='font-size: 12px; margin: 6px 0 3px 0;'><b>Payment Method: " + paymentMethod + "</b></p>");
        sb.append("<p style='font-size: 12px; margin: 3px 0;'>Tax: <b>" + tax + "</b> <span style='color: #555;'>" + taxNote + "</span></p>");
        sb.append("<p style='font-size: 12px; margin: 3px 0; font-family: monospace;'>Payment Approved " + ".".repeat(22) + "</p>");
        sb.append("<p style='font-size: 13px; font-weight: bold; margin: 5px 0;'>Remaining Balance: $" + String.format("%.2f", student.getBalance()) + "</p>");

        sb.append("<hr style='border: none; border-top: 2px solid #1a3a6b; margin: 8px 0;'>");

        // PICKUP CODE + BARCODE IMAGE
        sb.append("<div style='text-align: center;'>");
        sb.append("<p style='font-size: 15px; font-weight: bold; margin: 4px 0;'>Pickup Code: " + pickupNo + "</p>");
        sb.append("<img src='" + new java.io.File("images/barcode.png").toURI().toString() + "' width='220' height='60' style='margin: 6px 0;'/>");
        sb.append("<p style='font-family: monospace; font-size: 10px; margin: 2px 0 8px 0;'>" + pickupNo + "</p>");
        sb.append("</div>");

        sb.append("<hr style='border: none; border-top: 2px solid #1a3a6b; margin: 8px 0;'>");

        // THANK YOU + QR CODE IMAGE
        sb.append("<div style='text-align: center;'>");
        sb.append("<p style='font-style: italic; font-size: 13px; font-weight:bold; margin: 4px 0;'>Thank you for dining with Smart Dining!</p>");
        sb.append("<p style='font-style: italic; font-size: 12px; margin: 2px 0;'>Please share your feedback with us!</p>");
        sb.append("<p style='font-size: 12px; font-weight: bold; margin: 8px 0 4px 0;'>&#8212; SCAN HERE &#8212;</p>");
        sb.append("<img src='" + new java.io.File("images/QRcode.png").toURI().toString() + "' width='120' height='120' style='margin: 4px 0;'/>");
        sb.append("</div>");


        sb.append("<hr style='border: none; border-top: 2px solid #1a3a6b; margin: 10px 0 6px 0;'>");

        // FOOTER
        sb.append("<div style='text-align: center;'>");
        sb.append("<p style='font-size: 13px; color: #1a3a6b; font-weight: bold; margin: 2px 0; font-family: Georgia, serif; letter-spacing: 1px;'>SMART DINING &copy; 2026</p>");
        sb.append("<p style='font-size: 11px; margin: 2px 0;'>Healthy Choices &bull; Fast Service &bull; Student Savings</p>");
        sb.append("</div>");

        sb.append("</body></html>");
        return sb.toString();
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getStatus() {
        return status;
    }
    
    public String getPickupNo() {
        return pickupNo;
    }
    
    public String getOrderNo() {
        return orderNo;
    }
    
    public ArrayList<MenuItem> getCartItems() {
        return cartItems;
    }
}
