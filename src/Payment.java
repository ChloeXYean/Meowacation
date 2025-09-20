public abstract class Payment implements CustomerController.PaymentProcessor {
    protected String paymentMethod;
    protected double totalPrice;

    public Payment(String paymentMethod, double totalPrice) {
        this.paymentMethod = paymentMethod;
        this.totalPrice = totalPrice;
    }

    @Override
    public abstract void processPayment();

    @Override
    public void displayPaymentDetails() {
        System.out.println("Payment Method: " + paymentMethod);
        System.out.println("Total Price: RM " + totalPrice);
    }

    @Override
    public String getPaymentMethod() {
        return paymentMethod;
    }
}