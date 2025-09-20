import java.util.*;

public class Checkout {
    Scanner sc = new Scanner(System.in);
    BreakfastBooking bb = new BreakfastBooking();

    private String customerId;
    private String roomNumber;

    public Checkout(String customerId, String roomNumber){
        this.customerId=customerId;
        this.roomNumber=roomNumber;
    }

    public String getCustomerId(){
        return customerId;
    }

    public void setCustomerId(String customerId){
        this.customerId = customerId;
    }

    public String getRoomNumber(){
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber){
        this.roomNumber=roomNumber;
    }

    public void promptCheckOutDetails() {
        bb.readFromFile(customerId, roomNumber); // Read the latest customer booking data first
        Charges charges = new Charges(bb.getCustomerId(), bb.getRoomNumber(), bb.getOverallTotalPrice());
        charges.selectPaymentMethod();
    
        System.out.println("\n\nProcessing to Refund...");
        Refund refund = new Refund(this.getCustomerId(), this.getRoomNumber());
        refund.readRefundFile();
        System.out.println(refund.toString());
    }
    
    public String toString(){
        return "Room Number: "+roomNumber;
    }
}