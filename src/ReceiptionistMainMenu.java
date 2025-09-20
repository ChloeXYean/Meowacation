import java.util.ArrayList;
import java.util.Scanner;

public class ReceiptionistMainMenu {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        String staffID = Manager.getStaffID();


        clearScreen();
        System.out.println("========================================");
        System.out.println("||       RECEPTIONIST MAIN MENU       ||");
        System.out.println("========================================");
        System.out.println("|| [1] View Customer Profile          ||");
        System.out.println("|| [2] View Transaction History       ||");
        System.out.println("|| [3] Customer Checkout              ||");
        System.out.println("|| [4] Breakfast Booking              ||");
        System.out.println("|| [5] Room Availability              ||");
        System.out.println("|| [6] Feedback Support               ||");
        System.out.println("|| [7] Room Service                   ||");
        System.out.println("|| [8] Log Out                        ||");
        if (staffID.startsWith("M")) { // Only show this option for managers
            System.out.println("|| [9] Return to Manager Menu         ||");
        }
        System.out.println("|| [0] Exit                           ||");
        System.out.println("========================================");

        boolean loopMenu = true;
        while (loopMenu) {
            System.out.print("Enter your selection: ");
            String receptionistSelection = sc.nextLine();
            switch (receptionistSelection) {
                case "1":
                    CustomerProfile cp = new CustomerProfile();
                    cp.viewProfileForReceptionist();
                    loopMenu = false;
                    break;
                case "2":
                    TransactionHistory th = new TransactionHistory();
                    th.displayTransactionHistory();
                    loopMenu = false;
                    break;
                case "3":
                    ReceiptionistMainMenu.clearScreen();
                    System.out.println("====================================");
                    System.out.println("||            CHECKOUT            ||");
                    System.out.println("====================================");

                    boolean continueLooping = true;
                    while (continueLooping) {
                        System.out.print("Enter Customer ID: ");
                        String customerId = sc.nextLine().toUpperCase().trim();

                        if (!customerId.contains("CUST")) {
                            System.out.println("Invalid Customer ID. Must contain 'CUST'. Please try again.");
                            continue; // Go back to ask again
                        }

                        System.out.print("Enter Room Number: ");
                        String roomNumber = sc.nextLine();

                        RoomAvailability ra = new RoomAvailability();
                        ArrayList<String[]> bookings = ra.readBookingFile();

                        boolean found = false;
                        for (String[] booking : bookings) {
                            if (booking[1].equals(customerId) && booking[8].equals(roomNumber)) {
                                System.out.println("[Booking found. Processing to Additional Payment...]");
                                Checkout checkout = new Checkout(customerId, roomNumber);
                                checkout.promptCheckOutDetails();
                                found = true;
                                continueLooping = false; // Exit the loop
                                break; // Booking found, no need to check further
                            }
                        }
                        if (!found) {
                            System.out.println("ERROR: Booking not found or Customer ID and Room Number do not match. Please try again.");
                            // Loop continues to ask again
                        }
                    }
                    loopMenu = false;
                    break;
                case "4":
                    BreakfastBooking breakfastBooking = new BreakfastBooking();
                    breakfastBooking.promptBooking();
                    loopMenu = false;
                    break;

                case "5":
                    clearScreen();
                    RoomAvailability ra = new RoomAvailability();
                    System.out.println("\n[1] Display Availability\n[2] Modify Availability\n[3]Return to Main Menu\n[0]Exit");
                    System.out.print("\n\nSelect an option: ");
                    int answer = sc.nextInt();
                    sc.nextLine();
                    if (answer == 1) {
                        clearScreen();
                        ra.displayAvailabilityStaff();
                    } else if (answer == 2) {
                        clearScreen();
                        ra.modifyAvailability();
                    } else if (answer == 3) {
                        ReceiptionistMainMenu.clearScreen();
                        System.out.println("\n[Returning to Main Menu...]\n");
                        loopMenu = false;
                        ReceiptionistMainMenu.main(null);
                    } else if (answer == 0) {
                        System.exit(0);
                    } else {
                        System.out.println("Invalid input. Please select option within 0-3.");
                    }
                    loopMenu = false;
    
                    break;
                case "6":
                    clearScreen();
                    FeedbackSupport feedbackSupport = new FeedbackSupport();
                    feedbackSupport.promptComplaintStaff();
                    loopMenu = false;
                    break;
                case "7":
                    clearScreen();
                    RoomService roomService = new RoomService();
                    roomService.displayRoomService();
                    loopMenu = false;
                    break;
                case "8":
                    System.out.print("Logging out...");
                    Manager.setStaffID(null);
                    loopMenu = false;
                    CustomerController cc = new CustomerController();
                    cc.logout();
                    break;
                case "9":
                    if (staffID.startsWith("M")) {
                        ReceiptionistMainMenu.clearScreen();
                        System.out.println("\n[Returning to Manager Menu...]\n");
                        HotelManagerMain.main(null); // Return to Manager Menu
                    } else {
                        System.out.println("Access denied. Only managers can access this option.");
                    }
                    break;
                case "0":
                    System.exit(0);
                default:
                    System.out.println("ERROR, please select again.");
            }
        }
    }

    public static void clearScreen() {
        System.out.println("\033c");
    }
}
