import java.io.*;
import java.util.Scanner;

public class Charges extends Checkout {
    private Scanner sc = new Scanner(System.in);  

    //cash
    private double cash;
    private double balance;
    private double totalAmount;

    public Charges(String customerId, String roomNumber, double totalAmount){
        super(customerId, roomNumber);
        this.totalAmount = totalAmount;
        this.cash = 0;
        this.balance = 0;
    }

    public boolean isPaymentDoneInFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader("BreakfastBooking.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String fileCustomerId = parts[0];
                    String fileRoomNumber = parts[1];
                    String status = parts[3].trim();
    
                    if (fileCustomerId.equals(getCustomerId()) && fileRoomNumber.equals(getRoomNumber())) {
                        return status.equalsIgnoreCase("DONE");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error checking payment status: " + e.getMessage());
        }
        return false;
    }
    
    public boolean doesBreakfastBookingExist() {
        try (BufferedReader reader = new BufferedReader(new FileReader("BreakfastBooking.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String fileCustomerId = parts[0];
                    String fileRoomNumber = parts[1];
    
                    if (fileCustomerId.equals(getCustomerId()) && fileRoomNumber.equals(getRoomNumber())) {
                        return true; // Found a matching record
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Breakfast booking file not found.");
            return false;
        } catch (IOException e) {
            System.out.println("Error checking breakfast bookings: " + e.getMessage());
        }
        return false; // No matching record found
    }

    public double getBreakfastBookingAmount() {
        try (BufferedReader reader = new BufferedReader(new FileReader("BreakfastBooking.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String fileCustomerId = parts[0];
                    String fileRoomNumber = parts[1];
    
                    if (fileCustomerId.equals(getCustomerId()) && fileRoomNumber.equals(getRoomNumber())) {
                        return Double.parseDouble(parts[2]); // Return the amount
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Breakfast booking file not found.");
        } catch (IOException e) {
            System.out.println("Error reading breakfast bookings: " + e.getMessage());
        }
        return 0.0; // Default if not found
    }

    public void updatePaymentStatusInFile() {
        File inputFile = new File("BreakfastBooking.txt");
        File tempFile = new File("temp.txt");
        boolean recordFound = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            
            String currentLine;

            while ((currentLine = reader.readLine()) != null) {
                String[] parts = currentLine.split("\\|");
                if (parts.length >= 4) {
                    String fileCustomerId = parts[0];
                    String fileRoomNumber = parts[1];

                    if (fileCustomerId.equals(super.getCustomerId()) && fileRoomNumber.equals(super.getRoomNumber())) {
                        // Update the payment status to DONE
                        parts[3] = "DONE";
                        currentLine = String.join("|", parts);
                        recordFound = true;
                    }
                }
                writer.write(currentLine);
                writer.newLine();
            }

            if (!recordFound) {
                System.out.println("ERROR: No breakfast booking record found for customer " + 
                                   super.getCustomerId() + " in room " + super.getRoomNumber());
            }

        } catch (IOException e) {
            System.out.println("An error occurred while updating payment status.");
            e.printStackTrace();
        }

        // Replace the original file with the updated temp file
        if (inputFile.delete()) {
            tempFile.renameTo(inputFile);
        }
        
        // Provide confirmation only if a record was found and updated
        if (recordFound) {
            System.out.println("[Payment status updated successfully to DONE]");
        }
    }

    public void cashPayment(){
        System.out.println("TOTAL: RM" + totalAmount);
        System.out.println();

        boolean paymentFail = true;
        do {
            System.out.print("Enter cash amount: ");
            cash = sc.nextDouble();

            if (cash >= totalAmount) {
                System.out.println("\nPayment Successful!\n");
                balance = cash - totalAmount;
                System.out.println("Balance: RM" + balance);
                paymentFail = false;
                break;
            } else {
                System.out.println("ERROR: cash amount lesser than required. Please try again.\n");
            }
        } while (paymentFail);
    }

    public void cardPayment(){
        System.out.println("Please insert card or tap to pay wave.");
        System.out.println("Transaction processing..............");
        System.out.println("Payment Successful!");
    }

    public void ewalletPayment(){
        System.out.println("Please scan QR to pay.");
        System.out.println("Transaction processing..............");
        System.out.println("Payment Successful!");      
    }

    public void selectPaymentMethod(){
        // First check if there's a booking record for this customer and room
        if (!doesBreakfastBookingExist()) {
            System.out.println("ERROR: No breakfast booking found for customer " + 
                              getCustomerId() + " in room " + getRoomNumber());
            return;
        }
            
        // Get the actual amount from the file
        double bookingAmount = getBreakfastBookingAmount();
        if (bookingAmount > 0) {
            totalAmount = bookingAmount;
        }
        
        // Check if payment is already done
        if (isPaymentDoneInFile()) {
            System.out.println("Payment has already been completed for customer " + 
                              getCustomerId() + " in room " + getRoomNumber() + ". Thank you!");
            boolean exitLoop = true;
            while(exitLoop){
                System.out.println("\n\nPress [1] to return to Main Menu, [0] to Exit.");
                int exitAns = sc.nextInt();
                sc.nextLine();
                if(exitAns == 1){
                    exitLoop=false;
                    ReceiptionistMainMenu.main(null);
                }
                else if (exitAns == 0){
                    System.out.println("Exiting...");
                    exitLoop=false;
                    System.exit(0);
                }
                else{
                    System.out.println("ERROR: Please try again.");
                }
            }
            return; // Exit the method if payment is already done
        }
        
        String promptMethod;
        
        System.out.println("\n====================================");
        System.out.println("||    BREAKFAST BOOKING PAYMENT   ||");
        System.out.println("====================================");
        System.out.println("CUSTOMER ID: " + getCustomerId());
        System.out.println("ROOM NUMBER: " + getRoomNumber());
        System.out.println("TOTAL: RM" + totalAmount);
        System.out.println();

        System.out.println("==============================");
        System.out.println("||      PAYMENT METHOD      ||");
        System.out.println("==============================");
        System.out.println("|| [1] Cash                 ||");
        System.out.println("|| [2] Visa Card            ||");
        System.out.println("|| [3] E-Wallet             ||");
        System.out.println("|| [4] Return to Main Menu  ||");
        System.out.println("|| [0] Exit                 ||");
        System.out.println("==============================");
        System.out.print("Select a Payment Method: ");
        promptMethod = sc.nextLine();

        boolean paidCheck = true;
        while(paidCheck){
            switch (promptMethod) {
                case "1":
                    cashPayment();
                    updatePaymentStatusInFile();
                    paidCheck = false;
                    break;
                case "2":
                    cardPayment();
                    updatePaymentStatusInFile();
                    paidCheck = false;
                    break;
                case "3":
                    ewalletPayment();
                    updatePaymentStatusInFile(); // Added this line to update status for ewallet too
                    paidCheck = false;
                    break;
                case "4":
                    ReceiptionistMainMenu.main(null);
                    paidCheck = false;
                    break;
                case "0":
                    System.out.println("[Exiting system...]");
                    paidCheck = false;
                    System.exit(0);
                    break;
                default:
                    System.out.println("ERROR: Please input within the range only. Please try again.\n");
                    System.out.print("Select a Payment Method: ");
                    promptMethod = sc.nextLine();
            }
        }
    }

    @Override
    public String toString(){
        return super.toString() + "\nTotal Amount: RM" + totalAmount;
    }
}