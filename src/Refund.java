import java.io.*;

public class Refund extends Checkout{
    private double totalRefund;
    private int refundType;
    private String refundNotes;
    private final double DEPOSIT = 200;

    //constructor
    public Refund(String customerId, String roomNumber){
        super(customerId,roomNumber);
        totalRefund=0.0;
        refundType=0;
        refundNotes="";
        // Removed readRefundFile() from constructor to avoid double reading
    }

    //getter
    public double getTotalRefund(){
        return totalRefund;
    }
    public int getRefundType(){
        return refundType;
    }
    public String getRefundNotes(){
        return refundNotes;
    }

    //setter
    public void setRefundType(int refundType){
        this.refundType=refundType;
    }
    public void setRefundNotes(String refundNotes){
        this.refundNotes=refundNotes;
    }

    //method
    public void readRefundFile(){
        boolean recordFound = false;
        try (BufferedReader reader = new BufferedReader(new FileReader("refund.txt"))){
            String line;
            while ((line = reader.readLine()) != null) {
                // Fixed the split by properly escaping the pipe character
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    int fileRefundType = Integer.parseInt(parts[0].trim());
                    String fileCustomerId = parts[1].trim();
                    String fileRoomNumber = parts[2].trim();
    
                    // Only process if it matches this object's ID and room
                    if (fileCustomerId.equals(this.getCustomerId()) && fileRoomNumber.equals(this.getRoomNumber())) {
                        this.setRefundType(fileRefundType);
                        recordFound = true;
                        break; // Stop after finding the correct entry
                    }
                }
            }
            
            // Add debug message if no record found
            if (!recordFound) {
                System.out.println("Debug: No record found for customer ID " + this.getCustomerId() + 
                                  " and room " + this.getRoomNumber());
            }
            
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            e.printStackTrace(); // Added for better debugging
        }
    }

    public double refundOfDeposit(){
        switch(refundType){
            case 1: //no issue
                totalRefund=DEPOSIT; // 100% refund
                break;
            case 2: //minor damage
                totalRefund=DEPOSIT*0.8;
                break;
            case 3: //moderate damage
                totalRefund=DEPOSIT*0.5;
                break;
            case 4: //serious damage
                totalRefund=0.0;
                break;
            default:
                System.out.println("Damage record not found!");
                totalRefund=0.0; // Clearly set the default value
        }
        return totalRefund;
    }

    public String displayRefundNotes(){
        switch(refundType){
            case 1: //no issue
                refundNotes="Fully return, no additional charges.";
                break;
            case 2: //minor damage
                refundNotes="80% return, minor damage found.";
                break;
            case 3: //moderate damage
                refundNotes="Half return, moderate damage found.";
                break;
            case 4: //serious damage
                refundNotes="No return, serious damage found.";
                break;
            default:
                refundNotes="No damage record found.";
        }
        return refundNotes;
    }
    
    public String toString(){
            System.out.println("====================================");
            System.out.println("||             REFUND             ||");
            System.out.println("====================================");
            System.out.println(super.toString());
            System.out.println("Total refund: " + refundOfDeposit());
            System.out.println("Notes: " + displayRefundNotes());
            updateBookingFile(); 
            System.out.println("\nEnter to return to main menu: ");
            String answer = sc.nextLine();
            ReceiptionistMainMenu.main(null); // Call the void method separately
            return ""; // Return an empty string or some other meaningful value
        }

    public void updateBookingFile(){
        RoomAvailability ra = new RoomAvailability();
        ra.readBookingFile();
        
        boolean recordUpdated = false;

        for (String[] booking : ra.bookings) {
            if (booking[1].equals(this.getCustomerId()) && booking[8].equals(this.getRoomNumber())) {
                booking[5] = "CHECKED_OUT"; 
                recordUpdated = true;
                break; 
            }
        }
    
        if (recordUpdated) {
            ra.writeBookingFile();
            System.out.println("Booking status updated to CHECKED_OUT for Customer ID: " + this.getCustomerId() +
                               " and Room Number: " + this.getRoomNumber());
        } else {
            System.out.println("No matching booking found for Customer ID: " + this.getCustomerId() +
                               " and Room Number: " + this.getRoomNumber());
        }
    }
    }