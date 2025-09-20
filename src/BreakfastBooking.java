import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class BreakfastBooking {
    private String customerId;
    private int numberOfPaxPerRoom;
    public static final double BREAKFAST_PRICE = 35.0;
    private double overallTotalPrice;
    private double totalPricePerDay;
    private String roomNumber;
    private LocalDate bookingDate;
    private String paymentStatus;

    //No arg constructor
    public BreakfastBooking(){
        customerId="";
        numberOfPaxPerRoom = 0;
        overallTotalPrice = 0.0;
        totalPricePerDay = 0.0;
        roomNumber = "";
        bookingDate = null;
        paymentStatus="PENDING";
    }

    //arg constructor
    public BreakfastBooking(String paymentStatus){
        customerId="";
        numberOfPaxPerRoom = 0;
        overallTotalPrice = 0.0;
        totalPricePerDay = 0.0;
        roomNumber = "";
        bookingDate = null;
        this.paymentStatus = paymentStatus;
    }

    //Getter
    public String getCustomerId(){
        return customerId;
    }

    public int getNumberOfPaxPerRoom(){
        return numberOfPaxPerRoom;
    }
    public double getTotalPricePerDay(){
        return totalPricePerDay;
    }
    public double getOverallTotalPrice(){
        return overallTotalPrice;
    }
    public String getRoomNumber(){
        return roomNumber;
    }
    public LocalDate getBookingDate(){
        return bookingDate;
    }

    public String getPaymentStatus(){
        return paymentStatus;
    }

    //Setter
    public void setCustomerId(String customerId){
        this.customerId=customerId;
    }
    public void setNumberOfPaxPerRoom(int numberOfPaxPerRoom){
        this.numberOfPaxPerRoom = numberOfPaxPerRoom;
    }
    public void setTotalPricePerDay(double totalPricePerDay){
        this.totalPricePerDay = totalPricePerDay;
    }
    public void setOverallTotalPrice(double overallTotalPrice){
        this.overallTotalPrice = overallTotalPrice;
    }
    public void setRoomNumber(String roomNumber){
        this.roomNumber = roomNumber;
    }

    public void setPaymentStatus(String paymentStatus){
        this.paymentStatus=paymentStatus;
    }

    public void readFromFile(String targetCustomerId, String targetRoomNumber) {
        try (BufferedReader reader = new BufferedReader(new FileReader("BreakfastBooking.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String fileCustomerId = parts[0];
                    String fileRoomNumber = parts[1];

                    if (fileCustomerId.equals(targetCustomerId) && fileRoomNumber.equals(targetRoomNumber)) {
                        customerId = fileCustomerId;
                        roomNumber = fileRoomNumber;
                        overallTotalPrice = Double.parseDouble(parts[2]);
                        paymentStatus = parts[3];
                        break; // Found match, stop
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("ERROR: No previous booking found.");
        } catch (IOException e) {
            System.out.println("An error occurred while reading the file.");
            e.printStackTrace();
        }
    }
    
    public void writeIntoFile(String customerId, String roomNumber, double todayPricePerDay) {
        File file = new File("BreakfastBooking.txt");
        ArrayList<String> updatedLines = new ArrayList<>();
        boolean found = false;
        double updatedTotal = todayPricePerDay;
        String currentPaymentStatus = "PENDING"; // Default status for new entries
    
        // Read existing lines and update if match found
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 4 && parts[0].equals(customerId) && parts[1].equals(roomNumber)) {
                        // Found an existing entry - add today's breakfast price to the overall total
                        double existingTotal = Double.parseDouble(parts[2]);
                        updatedTotal = existingTotal + todayPricePerDay;
                        currentPaymentStatus = parts[3]; // Keep existing payment status
                        updatedLines.add(customerId + "|" + roomNumber + "|" + updatedTotal + "|" + currentPaymentStatus);
                        found = true;
                    } else {
                        updatedLines.add(line);
                    }
                }
            } catch (IOException e) {
                System.out.println("[Error reading BreakfastBooking.txt: " + e.getMessage() + "]");
                return;
            }
        }
    
        // If this is the first booking for this customer+room
        if (!found) {
            updatedLines.add(customerId + "|" + roomNumber + "|" + todayPricePerDay + "|" + currentPaymentStatus);
        }
    
        // Rewrite the whole file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String updatedLine : updatedLines) {
                bw.write(updatedLine);
                bw.newLine();
            }
            System.out.println("\n[Breakfast booking saved successfully!]");
            System.out.println("Overall total price: RM" + updatedTotal);
            System.out.println("Payment status: " + currentPaymentStatus);
        } catch (IOException e) {
            System.out.println("[Error writing to BreakfastBooking.txt: " + e.getMessage() + "]");
        }
    
        overallTotalPrice = updatedTotal; // reflect the total in the object too
        paymentStatus = currentPaymentStatus; // update payment status in object
    }
    
    public void promptBooking() {
        ReceiptionistMainMenu.clearScreen();
        
        System.out.println("====================================");
        System.out.println("||       BREAKFAST BOOKING        ||");
        System.out.println("====================================");
        Scanner sc = new Scanner(System.in);
        
        boolean loopBreakfastBooking = true;
        while(loopBreakfastBooking) {
            System.out.print("Enter customer ID: ");
            customerId = sc.nextLine().toUpperCase().trim();     

            if(customerId.contains("CUST")) {
                System.out.print("Enter Room Number: ");
                roomNumber = sc.nextLine();
                
                // Read existing breakfast booking data if available
                readFromFile(customerId, roomNumber);

                RoomAvailability ra = new RoomAvailability();
                ArrayList<String[]> bookings = ra.readBookingFile();
                
                boolean found = false;
                boolean validBookingStatus = false;
                
                for (String[] booking : bookings) {
                    // Check if this is the correct customer and room
                    if (booking[1].equals(customerId) && booking[8].equals(roomNumber)) {
                        found = true;
                        
                        // Check booking status
                        if (booking[5].equals("CHECKED_IN")) {
                            validBookingStatus = true;
                            
                            System.out.print("Enter number of pax for breakfast: ");
                            numberOfPaxPerRoom = sc.nextInt();
                            sc.nextLine(); // Consume newline left-over

                            // Set date
                            bookingDate = LocalDate.now();

                            System.out.println("==================================================================");
                            System.out.println("Customer ID: " + customerId);
                            System.out.println("Room Number: " + roomNumber);
                            System.out.println("Booking Date: " + bookingDate);
                            System.out.println("Number of Pax: " + numberOfPaxPerRoom);
                            
                            double pricePerDay = calculatePricePerDay();
                            System.out.println("Breakfast Price for today: RM" + pricePerDay);
                            
                            // Calculate total price (today + previous days if any)
                            writeIntoFile(customerId, roomNumber, pricePerDay);
                            //System.out.println("Overall Total Price for all breakfast bookings: RM" + overallTotalPrice);
                
                            boolean testLoop = true;
                            while (testLoop){
                            System.out.print("\n[1] Continue\n[2] Return to Main Menu\n[0] Exit\nSelect an option: ");
                            int loopingAnswer = sc.nextInt();
                            sc.nextLine();
                            
                            if (loopingAnswer == 1) {
                                ReceiptionistMainMenu.clearScreen();
                                System.out.println("\n[Continue]\n");
                                testLoop = false; 
                                break; // Break out of the booking loop
                            }
                            else if (loopingAnswer == 0) {
                                loopBreakfastBooking=false;
                                System.exit(0);
                            } 
                            else if (loopingAnswer == 2) {
                                ReceiptionistMainMenu.clearScreen();
                                System.out.println("\n[Returning to Main Menu...]\n");
                                testLoop = false;
                                loopBreakfastBooking = false; // Exit the breakfast booking loop
                                ReceiptionistMainMenu.main(null);
                                break;
                            } 
                            else {
                                System.out.println("ERROR: Please enter 1 to continue, 2 to return to main menu, or 0 to exit.");
                            }
                        }

                        } 
                        else if (booking[5].equals("PENDING")) {
                            System.out.println("ERROR: Customer hasn't checked in yet.");
                            break;
                        } 
                        else if (booking[5].equals("CANCELED")) {
                            System.out.println("ERROR: Booking has been canceled.");
                            break;
                        }
                        else {
                            System.out.println("ERROR: Invalid booking status: " + booking[5]);
                            break;
                        }
                    }
                }
                
                if (!found) {
                    System.out.println("ERROR: No matching booking found based on your Customer ID and room Number. Please try again.");
                } 
                else if (found && !validBookingStatus) {
                    System.out.println("Would you like to enter another Customer ID and Room Number?");
                    System.out.print("[1] Yes\n[2] Return to Main Menu\n[0] Exit\nSelect an option: ");
                    int option = sc.nextInt();
                    sc.nextLine();
                    
                    if (option == 2) {
                        ReceiptionistMainMenu.clearScreen();
                        System.out.println("\n[Returning to Main Menu...]\n");
                        loopBreakfastBooking = false;
                        ReceiptionistMainMenu.main(null);
                    } 
                    else if (option == 0) {
                        System.exit(0);
                    }
                    // If option == 1, continue the loop
                }
            }
            else {
                System.out.println("ERROR: Invalid Customer ID, must contain CUST.");
            }
        }
    }

    public double calculatePricePerDay(){
        totalPricePerDay = numberOfPaxPerRoom * BREAKFAST_PRICE;
        return totalPricePerDay;
    }

    public double calculateBreakfastTotal(){ //should include in payment
        overallTotalPrice += totalPricePerDay;
        return overallTotalPrice;
    }
}