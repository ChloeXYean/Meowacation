import java.text.SimpleDateFormat;
import java.util.Date;

public class Transaction {
    private String transactionId;
    private String customerId;
    private String bookingId; // Added bookingId
    private String roomType;
    private int nights;
    private double totalPrice;
    private String paymentMethod;
    private Date date;

    // Constructor to initialize from a string (e.g., from a file)
    public Transaction(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 6) { // Expecting exactly 6 parts
            throw new IllegalArgumentException("Invalid transaction data format: " + line);
        }
        try {
            this.transactionId = parts[0];
            this.customerId = parts[1];
            this.bookingId = parts[2];
            this.paymentMethod = parts[3];
            this.totalPrice = Double.parseDouble(parts[4]);
    
            // Parse the date string into a Date object
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            this.date = sdf.parse(parts[5]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid transaction data format: " + line, e);
        }
    }

    public Transaction(String transactionId, String customerId, String bookingId, String paymentMethod, double totalPrice, Date date) {
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.bookingId = bookingId; // Initialize bookingId
        this.paymentMethod = paymentMethod;
        this.totalPrice = totalPrice;
        this.date = (date != null) ? (Date) date.clone() : null;
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getBookingId() { // Added getter for bookingId
        return bookingId;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getNights() {
        return nights;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public Date getDate() {
        return date;
    }

    // Display transaction details
    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm:ss");
        return transactionId + "|" + customerId + "|" + bookingId + "|" + paymentMethod + "|" + totalPrice + "|" + sdf.format(date);
    }
}