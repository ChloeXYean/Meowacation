import java.io.*;
import java.text.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class CustomerController {

    private Scanner scanner;
    private RoomAvailability roomAvailability;
    private static int transactionCounter = 1;

    // Room price
    //change to array
    private static int standardRoomPrice = 150;
    private static int deluxeRoomPrice = 250;
    private static int familyRoomPrice = 350;
    private static int suitePrice = 600;
    private static int executiveRoomPrice = 350;

    //File
    private static final String CUSTOMER_FILE = "customer.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String ROOM_FILE = "room.txt";

    private static Customer loggedInCustomer = null;

    private static final int DEPOSIT = 200;
    private static final double SST = 0.06;

    //Date Format
    private static final DateTimeFormatter INVOICE_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; //"yyyy-MM-dd"
    private static final DateTimeFormatter BOOKING_HISTORY_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    public void setLoggedInCustomer(Customer customer) {
        loggedInCustomer = customer;
    }

    public CustomerController(){
        scanner = new Scanner(System.in);
        roomAvailability = new RoomAvailability(); //initialize RoomAvailability instance
    }

    public void custRegister() {
        System.out.println("===============================================");
        System.out.println("||             Customer Register             ||");
        System.out.println("===============================================");
    
        String username;
        do {
            System.out.print("Enter username: ");
            username = scanner.nextLine().trim();
    
            if (username.contains(",")) {
                System.out.println("\n[Username cannot contain ','. Please try another.]");
                continue;
            }
            if (searchCustomer(username) != null) {
                System.out.println("\n[Username already taken. Try another one.]\n");
                continue;
            }
            break;
        } while (true);
    
        System.out.print("Enter fullname: ");
        String fullname = scanner.nextLine().trim();
    
        String password;
        while (true) {
            System.out.print("Enter password (must be more than 6 characters and contain at least one uppercase letter): ");
            password = scanner.nextLine().trim();
    
            if (password.length() > 6 && password.matches(".*[A-Z].*")) {
                break;
            } else {
                System.out.println("\n[Invalid password. Please ensure it is more than 6 characters and contains at least one uppercase letter]\n");
            }
        }
    
        String phoneNo;
        while (true) {
            System.out.print("Enter phone number (e.g. 0121234567): ");
            phoneNo = scanner.nextLine().trim();
    
            if (phoneNo.length() == 10 && phoneNo.matches("\\d+")) {
                break;
            } else {
                System.out.println("\n[Invalid phone number format. Please enter exactly 10 digits]\n");
            }
        }
    
        String email;
        while (true) {
            System.out.print("Enter email: ");
            email = scanner.nextLine().trim();
    
            if (email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                break;
            } else {
                System.out.println("\n[Invalid email format. Please enter again]");
                System.out.println("[e.g. user@example.com]\n");
            }
        }
    
        // Generate Customer ID
        String customerId = generateCustomerId();
    
        //create new file if file is not exists
        File file = new File(CUSTOMER_FILE);
        if (!file.exists()) {
            try {
                file.createNewFile();
                System.out.println("Customer file created: " + file.getAbsolutePath());
            } catch (IOException e) {
                System.out.println("[Error creating customer file: " + e.getMessage() + "]");
                return;
            }
        }

        // Save customer to file
    String customerData = customerId + "|" + username + "|" + fullname + "|" + password + "|" + phoneNo + "|" + email;

    try (BufferedWriter bw = new BufferedWriter(new FileWriter(CUSTOMER_FILE, true))) {
        bw.write(customerData);
        System.lineSeparator();
        System.out.println("\n[Registered successfully! Your Customer ID is: " + customerId + "]\n");
        System.out.println("[Please login to continue]\n");
    } catch (IOException e) {
        System.out.println("\n[Error saving customer data: " + e.getMessage() + "]\n");
        e.printStackTrace();
    }
    
    }

    private String generateCustomerId(){
        File file = new File(CUSTOMER_FILE);
        int id = 1; // Start with ID 1 if the file is empty
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length > 0 && parts[0].startsWith("CUST")) {
                        try {
                            int currentId = Integer.parseInt(parts[0].substring(4)); // Extract numeric part of ID
                            if (currentId >= id) {
                                id = currentId + 1; // Increment ID
                            }
                        } catch (NumberFormatException e) {
                            // Ignore invalid IDs
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("[Error reading customer file: " + e.getMessage() + "]");
            }
        }
        return "CUST" + id; // Prefix the ID with "CUST"
    }

    //run customer main menu
    public void runCustMainMenu() {
        displayCustMainMenu();
        int choice;
        do {
            while (true) {
                System.out.print("Please choose an option: ");
                if (scanner.hasNextInt()) {
                    choice = scanner.nextInt();
                    scanner.nextLine();
                    break;
                } else {
                    System.out.println("Invalid input. Please enter a valid number.");
                    scanner.nextLine();
                }
            }

            switch (choice) {
                case 1:
                    clearScreen();
                    System.out.println("\n[View Profile selected]\n");
                    viewCustProfile();
                    break;
                case 2:
                    clearScreen();
                    System.out.println("\n[View Room Type selected]\n");
                    viewRoomType();
                    break;
                case 3:
                    clearScreen();
                    System.out.println("\n[View Room Availability selected]\n");
                    viewRoomAvailable();
                    break;
                case 4:
                    clearScreen();
                    System.out.println("\n[Book A Room selected]\n");
                    custBookRoom();
                    break;
                case 5:
                    clearScreen();
                    System.out.println("\n[View Booking History selected]\n");
                    viewBooking();
                    break;
                case 6:
                    clearScreen();
                    System.out.println("\n[Cancel Booking selected]\n");
                    cancelBooking();
                    break;
                case 7:
                    clearScreen();
                    System.out.println("\n[Check-in selected]\n");
                    custCheckIn();
                    break;
                case 8:
                    clearScreen();
                    System.out.println("\n[Check-out selected]\n");
                    custCheckOut();
                    break;
                case 9:
                    clearScreen();
                    System.out.println("\n[Log Out selected]\n");
                    logout();
                    break;
                case 0:
                    System.out.println("[Goodbye! Thanks for using our system!]");
                    System.exit(0);
                    break;
                default:
                    System.out.println("\nInvalid choice. Please enter your option again.\n");
                    break;
            }
        } while (choice != 0);
    }
    
    //log out
    public void logout() {
        clearScreen();
        System.out.println("[Logging out...]\n");
        loggedInCustomer = null; // Reset loggedInCustomer
        System.out.println("[You have been logged out. Returning to main menu...]\n");
        HotelMainMenu.main(new String[0]); 
    }

    //view customer profile
    public void viewCustProfile() {
        // Display the customer's profile
        System.out.println("================================================");
        System.out.println("||                Your Profile                ||");
        System.out.println("================================================");
        System.out.printf("|| %-20s: %-20s ||\n", "Customer id", loggedInCustomer.getCustomerId());
        System.out.printf("|| %-20s: %-20s ||\n", "Username", loggedInCustomer.getUsername());
        System.out.printf("|| %-20s: %-20s ||\n", "Full Name", loggedInCustomer.getFullName());
        System.out.printf("|| %-20s: %-20s ||\n", "Phone Number", loggedInCustomer.getPhoneNo());
        System.out.printf("|| %-20s: %-20s ||\n", "Email", loggedInCustomer.getEmail());
        System.out.println("================================================");

    
        // Prompt the user for an action
        int choice;
        while (true) {
            System.out.println("Select an option:");
            System.out.println("[1] Modify Profile");
            System.out.println("[0] Return to Customer Main Menu");
            System.out.print("Please choose an option: ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Clear the buffer
                if (choice == 0 || choice == 1) {
                    break;
                } else {
                    System.out.println("[Invalid option. Please enter 0 or 1]");
                }
            } else {
                System.out.println("[Invalid input. Please enter a number]\n");
                scanner.nextLine(); // Clear the invalid input
            }
        }
    
        if (choice == 0) {
            clearScreen();
            System.out.println("\n[Returning to Customer Main Menu...]\n");
            runCustMainMenu();
            return;
        }
        
        modifyProfile();
    }

        // Modify Profile
    public void modifyProfile() {
        int choice;
        while (true) {
            clearScreen();
            System.out.print("[Modify Profile selected]\n");
            displayModifyProfileMenu();
            System.out.print("Please choose an option: ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); // Clear the buffer
                if (choice >= 0 && choice <= 5) {
                    break;
                } else {
                    System.out.println("\n[Invalid option. Please enter 0-5.]\n");
                }
            } else {
                System.out.println("\n[Invalid input. Please enter a number.]\n");
                scanner.nextLine(); // Clear the invalid input
            }
        }
    
        if (choice == 0) {
            System.out.println("\n[Modification cancelled. Returning to Customer Main Menu...]\n");
            runCustMainMenu();
            return;
        }
    
        switch (choice) {
            case 1: // Modify Username
                System.out.print("Enter new username: ");
                String newUsername = scanner.nextLine().trim();
                if (newUsername.isEmpty()) {
                    System.out.println("\n[Username cannot be empty.]\n");
                    return;
                }
                if (searchCustomer(newUsername) != null) {
                    System.out.println("\n[Username already taken. Try another one.]\n");
                    return;
                }
                loggedInCustomer.setUsername(newUsername);
                break;
            case 2: // Modify Full Name
                System.out.print("Enter new full name: ");
                String newFullName = scanner.nextLine().trim();
                if (newFullName.isEmpty()) {
                    System.out.println("\n[Full name cannot be empty.]\n");
                    return;
                }
                loggedInCustomer.setFullName(newFullName);
                break;
    
            case 3: // Modify Password
                String newPassword;
                while (true) {
                    System.out.print("Enter new password (must be more than 6 characters and contain at least one uppercase letter): ");
                    newPassword = scanner.nextLine().trim();
                    if (newPassword.length() > 6 && newPassword.matches(".*[A-Z].*")) {
                        break;
                    } else {
                        System.out.println("\n[Invalid password. Please ensure it is more than 6 characters and contains at least one uppercase letter]\n");
                    }
                }
                loggedInCustomer.setPassword(newPassword);
                break;
    
            case 4: // Modify Phone Number
                String newPhoneNo;
                while (true) {
                    System.out.print("Enter new phone number (e.g. 0121234567): ");
                    newPhoneNo = scanner.nextLine().trim();
                    if (newPhoneNo.length() == 10 && newPhoneNo.matches("\\d+")) {
                        break;
                    } else {
                        System.out.println("\n[Invalid phone number format. Please enter exactly 10 digits]\n");
                    }
                }
                loggedInCustomer.setPhoneNo(newPhoneNo);
                break;
    
            case 5: // Modify Email
                String newEmail;
                while (true) {
                    System.out.print("Enter new email: ");
                    newEmail = scanner.nextLine().trim();
                    if (newEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                        break;
                    } else {
                        System.out.println("\n[Invalid email format. Please enter again]\n[e.g. user@example.com]\n");
                    }
                }
                loggedInCustomer.setEmail(newEmail);
                break;
        }
    
        // Update customer.txt
        updateCustomerFile();
        System.out.println("\n[Profile updated successfully!]\n");
    
        // Redisplay profile
        viewCustProfile();
    }

    //after modify profile update to the newest version
    private void updateCustomerFile() {
        File file = new File(CUSTOMER_FILE);
        if (!file.exists()) {
            System.out.println("[Error: Customer file does not exist.]");
            return;
        }
    
        StringBuilder newFileContent = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(CUSTOMER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length > 1 && parts[0].equals(loggedInCustomer.getCustomerId())) {
                    // Update the line with the latest loggedInCustomer data
                    line = loggedInCustomer.toString();
                }
                newFileContent.append(line).append("\n");
            }
        } catch (IOException e) {
            System.out.println("[Error reading customer file: " + e.getMessage() + "]");
            return;
        }
    
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CUSTOMER_FILE))) {
            bw.write(newFileContent.toString());
            System.out.println("[Customer file updated successfully!]");
        } catch (IOException e) {
            System.out.println("[Error writing to customer file: " + e.getMessage() + "]");
        }
    }
    
    //view room type
    public void viewRoomType(){
        int choice;
        displayRoomType();

        System.out.println("\n[1] Book a room");
        System.out.println("[2] View Room Availability");     
        System.out.println("[3] Return to Customer Main Menu");
        System.out.println("[0] Exit");

        do{
            while (true) {
                System.out.print("Please choose an option: ");
                if (scanner.hasNextInt()) { // Check if the input is an integer
                    choice = scanner.nextInt();
                    scanner.nextLine();
                    break; // Exit the loop if input is valid
                } else {
                    System.out.println("Invalid input. Please enter a valid number.");
                    scanner.nextLine(); // Clear the invalid input
                    choice = -1;
                    continue;
                }
            }

            switch (choice) {
                case 1:
                    clearScreen();
                    System.out.println("\n[Book A Room selected]\n");
                    custBookRoom();
                    break;
                case 2:
                    clearScreen();
                    System.out.println("\n[View Room Availability selected]\n");
                    viewRoomAvailable();
                    break;
                case 3:
                    clearScreen();
                    System.out.println("\n[Returning to Customer Main Menu...]\n");
                    runCustMainMenu();
                    break;
                case 0:
                    System.out.println("[Goodbye! Thanks for using our system!]");
                    System.exit(0);
                case 55:
                    displayRoomType();
                    break;
                default:
                    System.out.println("\nInvalid choice. Please enter your option again. \n[Note: Enter '55' for display menu again.]\n");
                    break;
            }
        }while (choice != 0);

    }
    //view room availability
    public void viewRoomAvailable(){
        roomAvailability.displayRoomAvailabilityCust();  //call method from RoomAvailability

        int choice;
        System.out.println("\n[1] Book a room");
        System.out.println("[2] View Room Type");     
        System.out.println("[3] Return to Customer Main Menu");
        System.out.println("[0] Exit");

        do{
            while (true) {
                System.out.print("Please choose an option: ");
                if (scanner.hasNextInt()) { // Check if the input is an integer
                    choice = scanner.nextInt();
                    scanner.nextLine();
                    break; // Exit the loop if input is valid
                } else {
                    System.out.println("Invalid input. Please enter a valid number.");
                    scanner.nextLine(); // Clear the invalid input
                    choice = -1;
                    continue;
                }
            }
    
            switch (choice) {
                case 1:
                    clearScreen();
                    System.out.println("\n[Book A Room selected]\n");
                    custBookRoom();
                    break;
                case 2:
                    clearScreen();
                    System.out.println("\n[View Room Type selected]\n");
                    viewRoomType();
                    break;
                case 3:
                    clearScreen();
                    System.out.println("\n[Returning to Customer Main Menu...]\n");
                    runCustMainMenu();
                    break;
                case 0:
                    System.out.println("[Goodbye! Thanks for using our system!]");
                    System.exit(0);
                case 55:
                    clearScreen();
                    displayRoomType();
                    break;
                default:
                    System.out.println("\nInvalid choice. Please enter your option again. \n[Note: Enter '55' for display menu again.]\n");
                    break;
            }
        }while(choice!=0);
        
    }

    //book a room
    public void custBookRoom() {
        while (true) {
            int choice;
            System.out.println("Available Room Types (per night):");
            System.out.println("[1] Standard Room: RM " + standardRoomPrice);
            System.out.println("[2] Deluxe Room: RM " + deluxeRoomPrice);
            System.out.println("[3] Family Room: RM " + familyRoomPrice);
            System.out.println("[4] Suite: RM " + suitePrice);
            System.out.println("[5] Executive Room: RM " + executiveRoomPrice);
            System.out.println("\n[6] Check Room Availability");
            System.out.println("[7] View Room Types");
            System.out.println("[8] Return to Customer Main Menu");
            System.out.println("[0] Exit");
    
            do {
                System.out.print("Please choose an option: ");
                if (scanner.hasNextInt()) {
                    choice = scanner.nextInt();
                    scanner.nextLine(); // Consume the newline
                    if (choice >= 0 && choice <= 8) { // Ensure valid range
                        break;
                    } else {
                        System.out.println("Invalid choice. Please enter a valid number.");
                    }
                } else {
                    System.out.println("Invalid input. Please enter a number.");
                    scanner.nextLine(); // Clear invalid input
                }
            } while (true);
    
            String roomType = "";
            int price = 0;
    
            switch (choice) {
                case 1:
                    roomType = "Standard Room";
                    price = standardRoomPrice;
                    break;
                case 2:
                    roomType = "Deluxe Room";
                    price = deluxeRoomPrice;
                    break;
                case 3:
                    roomType = "Family Room";
                    price = familyRoomPrice;
                    break;
                case 4:
                    roomType = "Suite";
                    price = suitePrice;
                    break;
                case 5:
                    roomType = "Executive Room";
                    price = executiveRoomPrice;
                    break;
                case 6:
                    clearScreen();
                    System.out.println("\n[Checking Room Availability...]");
                    viewRoomAvailable(); // Redirect to room availability
                    return; // Exit the method after viewing room availability
                case 7:
                    clearScreen();
                    System.out.println("\n[Viewing Room Types...]\n");
                    viewRoomType(); // Redirect to room types
                    return; // Exit the method after viewing room types
                case 8:
                    clearScreen();
                    System.out.println("\n[Returning to Customer Main Menu...]\n");
                    runCustMainMenu();
                    return;
                case 0:
                    System.out.println("[Goodbye! Thanks for using our system!]");
                    System.exit(0);
                default:
                    System.out.println("Invalid room type. Please select again.");
                    return;
            }
    
            // Check room availability and update status
            roomAvailability.readRoomFile();
            boolean isRoomAvailable = false;
            String selectedRoomNumber = "";
    
            for (String[] room : roomAvailability.rooms) {
                if (room[2].equals(roomType) && room[5].equalsIgnoreCase("Available")) {
                    isRoomAvailable = true;
                    selectedRoomNumber = room[0]; // Assign the room number
                    room[5] = "Occupied"; // Update the status to "Occupied"
                    break;
                }
            }
    
            if (!isRoomAvailable) {
                System.out.println("\n[" + roomType + " is not available.]\n");
                System.out.println("[1] Rechoose Room Type");
                System.out.println("[2] Return to Customer Main Menu");
                System.out.println("[0] Exit");
    
                int nextChoice;
                while (true) {
                    System.out.print("Please choose an option: ");
                    if (scanner.hasNextInt()) {
                        nextChoice = scanner.nextInt();
                        scanner.nextLine(); // Consume the newline
                        if (nextChoice >= 0 && nextChoice <= 2) {
                            break;
                        } else {
                            System.out.println("Invalid choice. Please enter 0, 1, or 2.");
                        }
                    } else {
                        System.out.println("Invalid input. Please enter a number.");
                        scanner.nextLine(); // Clear invalid input
                    }
                }
    
                switch (nextChoice) {
                    case 1:
                        clearScreen();
                        System.out.println("\n[Rechoosing Room Type...]\n");
                        displayRoomType();
                        continue; // Restart the loop to rechoose a room type
                    case 2:
                        clearScreen();
                        System.out.println("\n[Returning to Customer Main Menu...]\n");
                        runCustMainMenu();
                        return;
                    case 0:
                        System.out.println("[Goodbye! Thanks for using our system!]");
                        System.exit(0);
                }
            } else {
                System.out.println("\n[Room " + selectedRoomNumber + " has been successfully booked.]\n");
            }
    
            // Write the updated room data back to Room.txt
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(ROOM_FILE))) {
                for (String[] room : roomAvailability.rooms) {
                    writer.write(String.join("|", room));
                    writer.write(System.lineSeparator()); // Use system-dependent line separator
                }
            } catch (IOException e) {
                System.out.println("[Error updating room status: " + e.getMessage() + "]");
                return;
            }
    
            // Get the check-in date
            DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd

            // --- Get the check-in date using LocalDate ---
            LocalDate checkInDate = null; // Changed from Date to LocalDate
            while (true) {
                System.out.print("Enter check-in date (yyyy-MM-dd): ");
                String checkInDateStr = scanner.nextLine().trim();
                try {
                    checkInDate = LocalDate.parse(checkInDateStr, dateFormatter); // Parse to LocalDate
                    // Ensure the check-in date is not in the past
                    if (checkInDate.isBefore(LocalDate.now())) { // Use LocalDate.now()
                        System.out.println("\n[Invalid date. Check-in date cannot be in the past.]\n");
                        continue; // Ask again
                    }
                    break; // Valid date entered
                } catch (DateTimeParseException e) { // Catch specific exception
                    System.out.println("\n[Invalid date format. Please enter in yyyy-MM-dd format.]\n");
                }
            }
            
            // --- Get the number of nights ---
            int nights;
            while (true) {
                System.out.print("Enter number of nights: ");
                if (scanner.hasNextInt()) {
                    nights = scanner.nextInt();
                    scanner.nextLine(); // Consume the newline
                    if (nights > 0) {
                        break;
                    } else {
                        System.out.println("[Number of nights must be positive]");
                    }
                } else {
                    System.out.println("[Invalid input. Please enter a valid number]");
                    scanner.nextLine(); // Clear invalid input
                }
            }
            
            // --- Calculate the check-out date using LocalDate ---
            LocalDate checkOutDate = checkInDate.plusDays(nights); // Use LocalDate.plusDays()
            
            // Generate a unique booking ID
            String bookingId = generateBookingId();
            
            // Calculate prices
            double subtotal = price * nights;
            double tax = subtotal * SST;
            double totalPrice = subtotal + tax + DEPOSIT;
            
            // --- Generate Invoice (pass LocalDate objects) ---
            generateInvoice(bookingId, roomType, nights, subtotal, tax, totalPrice, checkInDate, checkOutDate); 
            
            // --- Confirm booking ---
            System.out.print("Confirm booking? (y/n): ");
            String confirm;
            while (true) {
                try {
                    confirm = scanner.nextLine().trim().toLowerCase();
                    if (confirm.length() == 1 && (confirm.equals("y") || confirm.equals("n"))) {
                        break;
                    } else {
                        throw new IllegalArgumentException("[Invalid input. Please enter 'y' for yes or 'n' for no]");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                    System.out.print("Confirm booking? (y/n): ");
                }
            }
            
            if (confirm.equals("n")) {
                // *** Important: Need to revert room status if booking is cancelled here ***
                // Find the room again and set status back to "Available"
                boolean roomReverted = false;
                for (String[] room : roomAvailability.rooms) {
                     if (room[0].equals(selectedRoomNumber)) {
                          room[5] = "Available"; // Set back to Available
                          roomReverted = true;
                          break;
                     }
                }
                if (roomReverted) {
                     // Write the updated room data back to Room.txt
                     try (BufferedWriter writer = new BufferedWriter(new FileWriter(ROOM_FILE))) {
                         for (String[] room : roomAvailability.rooms) {
                             writer.write(String.join("|", room));
                             writer.newLine();
                         }
                      } catch (IOException e) {
                          System.out.println("[Error reverting room status after cancellation: " + e.getMessage() + "]");
                          // Continue anyway, but log the error
                      }
                 } else {
                      System.out.println("[Warning: Could not find room " + selectedRoomNumber + " to revert status after cancellation.]");
                 }
            
                System.out.println("\n[Booking cancelled. Returning to Customer Main Menu.]\n");
                runCustMainMenu();
                return;
            }
            
            
            // --- Save booking to file using the constructor that takes LocalDate ---
            Booking booking = new Booking(bookingId, loggedInCustomer.getCustomerId(), roomType, nights, totalPrice, "PENDING", checkInDate, checkOutDate, selectedRoomNumber); // Pass LocalDate
            
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE, true))) {
                bw.write(booking.toString()); // booking.toString() now handles formatting LocalDate back to String
                System.lineSeparator();                
                System.out.println("\n[Booking successful! Room " + selectedRoomNumber + " has been booked.]\n");
            } catch (IOException e) {
                System.out.println("[Error saving booking: " + e.getMessage() + "]");
                // Consider reverting room status here too if saving fails
                return;
            }
            
    
            // Jump to payment method
            System.out.println("\nProceeding to payment...");
            runPaymentMethod(totalPrice, bookingId);
            break; // Exit the loop after successful booking
        }
    }
    
    //cancel booking
    public void cancelBooking() {
        System.out.println("Your Bookings for Cancellation:\n");
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            System.out.println("\n[No bookings found]\n");
            return;
        }
    
        List<String[]> bookings = new ArrayList<>();
        int bookingCount = 0;
    
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 9 && parts[1].equals(loggedInCustomer.getCustomerId()) && !parts[5].equals("CANCELED")) {
                    bookings.add(parts);
                    bookingCount++;
                    System.out.printf("[%d] Booking ID: %s | Room: %s | Room Number: %s | Status: %s | Check-In: %s | Check-Out: %s\n",
                            bookingCount, parts[0], parts[2], parts[8], parts[5], parts[6], parts[7]);
                }
            }
        } catch (IOException e) {
            System.out.println("\n[Error reading bookings: " + e.getMessage() + "]\n");
            return;
        }
    
        if (bookingCount == 0) {
            System.out.println("[No active bookings available for cancellation.]");
            showPostCheckoutOptions();
            return;
        }
    
        int choice;
        while (true) {
            System.out.print("\nSelect a booking to cancel (1 - " + bookingCount + ", or '0' to cancel): ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 0 && choice <= bookingCount) {
                    break;
                } else {
                    System.out.println("\n[Invalid selection. Please choose a number between 1 and " + bookingCount + ", or '0' to cancel.]\n");
                }
            } else {
                System.out.println("\n[Invalid input. Please enter a number.]\n");
                scanner.nextLine();
            }
        }
    
        if (choice == 0) {
            System.out.println("\n[Cancellation process aborted. Returning to Customer Main Menu.]\n");
            runCustMainMenu();
            return;
        }
    
        // Update the selected booking to CANCELED
        String[] selectedBooking = bookings.get(choice - 1);
        String roomNumber = selectedBooking[8]; // Room number
        selectedBooking[5] = "CANCELED"; // Update status to CANCELED
    
        // Update Bookings.txt
        try {
            StringBuilder newFileContent = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts[0].equals(selectedBooking[0])) {
                    line = String.join("|", selectedBooking); // Update the booking line
                }
                newFileContent.append(line).append("\n");
            }
            br.close();
    
            BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE));
            bw.write(newFileContent.toString());
            bw.close();
    
            System.out.println("\n[Booking canceled successfully!]\n");
        } catch (IOException e) {
            System.out.println("\n[Error updating booking status: " + e.getMessage() + "]\n");
            return;
        }
    
        // Update Room.txt to set the room status to "Available"
        try {
            StringBuilder newFileContent = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(ROOM_FILE));
            String line;
            boolean roomUpdated = false;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if(parts.length > 5 && parts[0].equals(roomNumber) && parts[5].equals("Occupied")) {
                    parts[5] = "Available"; // Update room status to Available
                    line = String.join("|", parts);
                    roomUpdated = true;
                }
                newFileContent.append(line).append("\n");
            }
            br.close();
    
            if (!roomUpdated) {
                System.out.println("\n[Error: Room number " + roomNumber + " not found in ROOM_FILE.]\n");
            }
            
            BufferedWriter bw = new BufferedWriter(new FileWriter(ROOM_FILE));
            bw.write(newFileContent.toString());
            bw.close();
        } catch (IOException e) {
            System.out.println("\n[Error updating room status: " + e.getMessage() + "]\n");
        }

        showPostCheckoutOptions();
    }

    public void generateInvoice(String bookingId, String roomType, int nights, double subtotal, double tax, double totalPrice, LocalDate checkInDate, LocalDate checkOutDate) {
        clearScreen();
        System.out.println("\n================================================");
        System.out.println("||                   INVOICE                  ||");
        System.out.println("================================================");
        System.out.printf("|| %-20s: %-20s ||\n", "Booking ID", bookingId);
        System.out.printf("|| %-20s: %-20s ||\n", "Customer ID", loggedInCustomer.getCustomerId());
        System.out.printf("|| %-20s: %-20s ||\n", "Customer Name", loggedInCustomer.getFullName());
        System.out.printf("|| %-20s: %-20s ||\n", "Room Type", roomType);
        System.out.printf("|| %-20s: %-20d ||\n", "Nights", nights);
        System.out.printf("|| %-20s: %-20s ||\n", "Check-In Date", checkInDate.format(INVOICE_DATE_FORMATTER));
        System.out.printf("|| %-20s: %-20s ||\n", "Check-Out Date", checkOutDate.format(INVOICE_DATE_FORMATTER));
        System.out.printf("|| %-20s: RM %-17.2f ||\n", "Subtotal", subtotal);
        System.out.printf("|| %-20s: RM %-17.2f ||\n", "SST(6%)", tax);
        System.out.printf("|| %-20s: RM %-17.2f ||\n", "Deposit", (double) DEPOSIT); // Assuming DEPOSIT is a static final int
        System.out.printf("|| %-20s: RM %-17.2f ||\n", "Total Price", totalPrice);
        System.out.println("===============================================");
    }

    //generate booking id
    private String generateBookingId() {
        File file = new File(BOOKINGS_FILE);
        int maxId = 0; // Start with 0 to find the highest ID
    
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length > 0 && parts[0].startsWith("BK")) {
                        try {
                            int currentId = Integer.parseInt(parts[0].substring(2)); // Extract numeric part of ID
                            if (currentId > maxId) {
                                maxId = currentId; // Update maxId if currentId is larger
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("[Warning: Invalid booking ID format in file: " + parts[0] + "]");
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("[Error reading bookings file: " + e.getMessage() + "]");
            }
        }
    
        // Increment maxId to generate a new unique ID
        int newId = maxId + 1;
        return "BK" + newId; // Prefix the ID with "BK"
    }

    //view my booking
    public void viewBooking() {
        if (loggedInCustomer == null) {
            System.out.println("\n[Error: Not logged in. Please log in to view bookings.]\n");
            return;
        }
    
        System.out.println("Bookings for '" + loggedInCustomer.getUsername() + "':");
        boolean hasBookings = false;
    
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            System.out.println("\n[No bookings file found at " + BOOKINGS_FILE + "]\n");
            showPostCheckoutOptions();
            return;
        }
    
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
    
            System.out.println("=====================================================");
            System.out.println("||                  Booking History                ||");
            System.out.println("=====================================================");
    
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; 
    
                try {
                    Booking booking = new Booking(line);
    
                    if (booking.getCustomerId().equals(loggedInCustomer.getCustomerId())) {
                        hasBookings = true;
                        System.out.printf("|| %-16s : %-28s ||\n", "Booking ID", booking.getBookingId());
                        System.out.printf("|| %-16s : %-28s ||\n", "Room Number", booking.getSelectedRoomNumber());
                        System.out.printf("|| %-16s : %-28s ||\n", "Room Type", booking.getRoomType());
                        System.out.printf("|| %-16s : %-28d ||\n", "Nights", booking.getNights());
                        System.out.printf("|| %-16s : RM %-25.2f ||\n", "Total Price", booking.getTotalPrice());
                        System.out.printf("|| %-16s : %-28s ||\n", "Status", booking.getStatus());
                        System.out.printf("|| %-16s : %-28s ||\n", "Check-In Date", booking.getCheckInDate().format(BOOKING_HISTORY_DATE_FORMATTER));
                        System.out.printf("|| %-16s : %-28s ||\n", "Check-Out Date", booking.getCheckOutDate().format(BOOKING_HISTORY_DATE_FORMATTER));
                        System.out.println("=====================================================");
                    }
                } catch (Exception e) {
                    System.err.println("\n[Skipping invalid booking line: '" + line + "'. Error: " + e.getMessage() + "]\n");
                }
            }
        } catch (IOException e) {
            System.out.println("\n[Error reading bookings file: " + e.getMessage() + "]\n");
        }
    
        if (!hasBookings) {
            System.out.println("\n[No bookings found for your account]");
        }
        showPostCheckoutOptions();
    }
    //check-in
    public void custCheckIn() {
        if (loggedInCustomer == null) {
            System.out.println("\n[Please log in to check in.]\n");
            waitInput();
            clearScreen();
            return;
        }
    
        System.out.println("Your Pending Bookings for Check-in:");
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            System.out.println("\n[No bookings found]\n");
            System.out.println("\n[Returning to Customer Main Menu...]\n");
            waitInput();
            runCustMainMenu(); 
            return;
        }
    
        List<String[]> pendingBookings = new ArrayList<>();
        int bookingCount = 0;
    
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 9 && parts[1].equals(loggedInCustomer.getCustomerId()) && parts[5].equals("PENDING")) {
                    pendingBookings.add(parts);
                    bookingCount++;
                    System.out.printf("[%d] Booking ID: %s | Room: %s | Room Number: %s | Check-In: %s | Check-Out: %s\n",
                            bookingCount, parts[0], parts[2], parts[8], parts[6], parts[7]);
                }
            }
        } catch (IOException e) {
            System.out.println("\n[Error reading bookings: " + e.getMessage() + "]\n");
            System.out.println("\n[Returning to Customer Main Menu...]\n");
            waitInput();
            runCustMainMenu(); 
            return;
        }
    
        if (bookingCount == 0) {
            System.out.println("\n[No pending bookings available for check-in.]\n");
            System.out.println("\n[Returning to Customer Main Menu...]\n");
            waitInput();
            clearScreen();
            runCustMainMenu();
            return;
        }
    
        int choice;
        while (true) {
            System.out.print("Select a booking to check in (1 - " + bookingCount + ", or '0' to cancel): ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 0 && choice <= bookingCount) {
                    break;
                } else {
                    System.out.println("\n[Invalid selection. Please choose a number between 1 and " + bookingCount + ", or '0' to cancel.]\n");
                }
            } else {
                System.out.println("\n[Invalid input. Please enter a number.]\n");
                scanner.nextLine();
            }
        }
    
        if (choice == 0) {
            System.out.println("\n[Check-in cancelled. Returning to Customer Main Menu.]\n");
            runCustMainMenu(); 
            return;
        }
    
        String[] selectedBooking = pendingBookings.get(choice - 1);
        selectedBooking[5] = "CHECKED_IN";
    
        try {
            StringBuilder newFileContent = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE));
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 9 && parts[0].equals(selectedBooking[0])) {
                    line = String.join("|", selectedBooking);
                }
                newFileContent.append(line).append("\n");
            }
            br.close();
    
            BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE));
            bw.write(newFileContent.toString());
            bw.close();
    
            System.out.println("\n[Check-in successful!]");
        } catch (IOException e) {
            System.out.println("\n[Error updating booking status: " + e.getMessage() + "]\n");
            System.out.println("\n[Returning to Customer Main Menu...]\n");
            waitInput();
            clearScreen();
            runCustMainMenu(); 
            return;
        }
    
        showPostCheckoutOptions();
    }
    //check-out
    public void custCheckOut() {
        System.out.println("Your Bookings for Check-out:");
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) {
            System.out.println("\n[No bookings found]\n");
            showPostCheckoutOptions();
            return;
        }
    
        StringBuilder checkedInBookings = new StringBuilder();
        List<String[]> bookings = new ArrayList<>();
        int bookingCount = 0;
    
        try (BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|"); // Use "|" as the delimiter
                if (parts.length == 9) { 
                    String bookingCustomerId = parts[1];
                    String roomType = parts[2];
                    String status = parts[5];
                    String checkInDate = parts[6];
                    String checkOutDate = parts[7];
                    String roomNumber = parts[8];
    
                    if (bookingCustomerId.equals(loggedInCustomer.getCustomerId()) && status.equals("CHECKED_IN")) {
                        bookings.add(parts);
                        bookingCount++;
                        checkedInBookings.append(String.format("[%d] Booking ID: %s | Room: %s | Room Number: %s | Check-In: %s | Check-Out: %s\n",
                                bookingCount, parts[0], roomType, roomNumber, checkInDate, checkOutDate));
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("\n[Error reading bookings: " + e.getMessage() + "]\n");
            waitInput();
            clearScreen();
            showPostCheckoutOptions();
            return;
        }
    
        if (bookingCount == 0) {
            System.out.println("\n[No bookings available for check-out.]");
            waitInput();
            clearScreen();
            showPostCheckoutOptions();
            return;
        }
    
        System.out.println(checkedInBookings.toString());
    
        int choice;
        while (true) {
            System.out.print("Select a booking to check out ('0' to cancel): ");
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine();
                if (choice >= 0 && choice <= bookingCount) {
                    break;
                } else {
                    System.out.println("\n[Invalid selection. Please choose a number between 1 and " + bookingCount + ", or '0' to cancel.]\n");
                }
            } else {
                System.out.println("\n[Invalid input. Please enter a number.]\n");
                scanner.nextLine();
            }
        }
    
        if (choice == 0) {
            System.out.println("\n[Check-out cancelled. Returning to Customer Main Menu.]\n");
            waitInput();
            clearScreen();
            runCustMainMenu();
            return;
        }
    
        // Update the selected booking to CHECKED_OUT
        try {
            StringBuilder newFileContent = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE));
            String line;
    
            String selectedBookingId = bookings.get(choice - 1)[0]; // Get the Booking ID of the selected booking

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 9 && parts[0].equals(selectedBookingId)) {
                    parts[5] = "CHECKED_OUT"; // Update status to CHECKED_OUT
                    line = String.join("|", parts);
                }
                newFileContent.append(line).append("\n");
            }
            br.close();
    
            BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE));
            bw.write(newFileContent.toString());
            bw.close();
    
            System.out.println("\n[Check-out successful! Do return your room card to front desk and get your refund of deposits]");
        } catch (IOException e) {
            System.out.println("\n[Error updating booking status: " + e.getMessage() + "]\n");
        }
    
        //feedback
        custFeedback();
    }

    public void custFeedback(){
        clearScreen();
        System.out.println("\n=================================================");
        System.out.println("||                   Feedback                  ||");
        System.out.println("=================================================");
        System.out.println("Would you like to provide any feedbacks or complaints?");
        System.out.println("[1] Yes");
        System.out.println("[2] No");
        int feedbackChoice;
        while(true){
            System.out.print("Please choose an option: ");
            if(scanner.hasNextInt()){
                feedbackChoice = scanner.nextInt();
                scanner.nextLine();
                if(feedbackChoice == 1 || feedbackChoice == 2){
                    break;
                }else{
                    System.out.println("\n[Invalid option. Please enter 1 or 2]");
                }
            }else{
                System.out.println("\n[Invalid input. Please enter a number.]");
                scanner.nextLine();
            }
        }

        if(feedbackChoice == 1){
            clearScreen();
            FeedbackSupport feedbackSupport = new FeedbackSupport();
            feedbackSupport.promptComplaintCust();
        }else{
            System.out.println("\n[Goodbye!Thank you for your stay!]");
            System.exit(0);
        }
    }

    public void showPostCheckoutOptions() {
        int checkoutChoice;
        do {
            System.out.println("\nPlease choose an option:");
            System.out.println("[1] Return to Customer Main Menu");
            System.out.println("[0] Exit");
            System.out.print("Please choose an option: ");
            if (scanner.hasNextInt()) {
                checkoutChoice = scanner.nextInt();
                scanner.nextLine(); // Consume the newline
                if (checkoutChoice == 1) {
                    clearScreen();
                    System.out.println("\n[Returning to Main Menu...]\n");
                    runCustMainMenu();
                    return;
                } else if (checkoutChoice == 0) {
                    System.out.println("[Goodbye! Thanks for using our system!]");
                    System.exit(0);
                } else {
                    System.out.println("[Invalid option. Please enter 1 or 0.]");
                }
            } else {
                System.out.println("[Invalid input. Please enter a number.]");
                scanner.nextLine(); // Clear invalid input
            }
        } while (true);
    }

    //search customer is them in the customer file
    private Customer searchCustomer(String username) {
        File file = new File(CUSTOMER_FILE);
        if (!file.exists()) {
            System.out.println("[Error: Customer file does not exist. Creating a new file...]");
            try {
                file.createNewFile(); // Create the file if it does not exist
            } catch (IOException e) {
                System.out.println("[Error creating customer file: " + e.getMessage() + "]");
                return null;
            }
        }
    
        try (BufferedReader br = new BufferedReader(new FileReader(CUSTOMER_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|"); // Split using "|"
                if (parts.length >= 2) { // Ensure the array has at least 2 elements
                    String lineUsername = parts[1]; // Username is the second field
                    if (lineUsername.equals(username)) {
                        return new Customer(line); // Create a Customer object from the line
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("\n[Error searching customer: " + e.getMessage() + "]\n");
        }
        return null; // Customer not found
    }

    public interface PaymentProcessor {
        void processPayment(); // Method to process the payment
        void displayPaymentDetails(); // Method to display payment details
        String getPaymentMethod(); // Method to get the payment method name
    }

    public void runPaymentMethod(double totalPrice, String bookingId) {
    displayPaymentMethod();
    int choice;
    PaymentProcessor payment = null;

    do {
        System.out.print("Please choose a payment method: ");
        if (scanner.hasNextInt()) {
            choice = scanner.nextInt();
            scanner.nextLine(); // Consume the newline
            if (choice >= 0 && choice <= 4) {
                break;
            } else {
                System.out.println("[Invalid option. Please enter a valid number within 0-4!]");
            }
        } else {
            System.out.println("[Invalid input. Please enter a number.]");
            scanner.nextLine(); // Clear the invalid input
        }
    } while (true);

    switch (choice) {
        case 1: // TNG eWallet
            clearScreen();
            payment = new TNGPayment(totalPrice);
            break;
        case 2: // Credit Card
            clearScreen();
            System.out.print("Enter Credit Card Number: ");
            String cardNumber = scanner.nextLine().trim();
            while (!cardNumber.matches("\\d{16}")) { // Validate card number (16 digits)
                System.out.println("[Invalid card number. Please enter a valid 16-digit card number.]");
                System.out.print("Enter Credit Card Number: ");
                cardNumber = scanner.nextLine().trim();
            }

            System.out.print("Enter Card Expiry Date (MM/YY): ");
            String expiryDate = scanner.nextLine().trim();
            while (!expiryDate.matches("(0[1-9]|1[0-2])/(\\d{2})")) { // Validate expiry date format
                System.out.println("[Invalid expiry date. Please enter in MM/YY format.]");
                System.out.print("Enter Card Expiry Date (MM/YY): ");
                expiryDate = scanner.nextLine().trim();
            }

            System.out.print("Enter Cardholder Name: ");
            String cardHolderName = scanner.nextLine().trim();

            System.out.print("Enter CVV (3 digits): ");
            String cvv = scanner.nextLine().trim();
            while (!cvv.matches("\\d{3}")) { // Validate CVV (3 digits)
                System.out.println("[Invalid CVV. Please enter a valid 3-digit CVV.]");
                System.out.print("Enter CVV (3 digits): ");
                cvv = scanner.nextLine().trim();
            }

            payment = new CreditCardPayment(totalPrice, cardNumber, expiryDate, cardHolderName, cvv);
            break;
        case 3: // Debit Card
            clearScreen();
            System.out.print("Enter Debit Card Number: ");
            cardNumber = scanner.nextLine().trim();
            while (!cardNumber.matches("\\d{16}")) { // Validate card number (16 digits)
                System.out.println("[Invalid card number. Please enter a valid 16-digit card number.]");
                System.out.print("Enter Debit Card Number: ");
                cardNumber = scanner.nextLine().trim();
            }

            System.out.print("Enter Card Expiry Date (MM/YY): ");
            expiryDate = scanner.nextLine().trim();
            while (!expiryDate.matches("(0[1-9]|1[0-2])/(\\d{2})")) { // Validate expiry date format
                System.out.println("[Invalid expiry date. Please enter in MM/YY format.]");
                System.out.print("Enter Card Expiry Date (MM/YY): ");
                expiryDate = scanner.nextLine().trim();
            }

            System.out.print("Enter Cardholder Name: ");
            cardHolderName = scanner.nextLine().trim();

            System.out.print("Enter CVV (3 digits): ");
            cvv = scanner.nextLine().trim();
            while (!cvv.matches("\\d{3}")) { // Validate CVV (3 digits)
                System.out.println("[Invalid CVV. Please enter a valid 3-digit CVV.]");
                System.out.print("Enter CVV (3 digits): ");
                cvv = scanner.nextLine().trim();
            }

            payment = new DebitCardPayment(totalPrice, cardNumber, expiryDate, cardHolderName, cvv);
            break;
        case 0:
            System.out.println("Payment cancelled. Returning to Customer Main Menu.");
            return;
        default:
            System.out.println("[Invalid choice. Please try again.]");
            return;
    }

    // Process the payment
    if (payment != null) {
        payment.processPayment();
        payment.displayPaymentDetails();

        // Generate a unique transaction ID
        String transactionId = generateTransactionId();

        // Save the transaction details to a file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("transactions.txt", true))) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"); // Define the desired date format
            String formattedDate = sdf.format(new Date()); // Format the current date

            String transactionDetails = transactionId + "|" + loggedInCustomer.getCustomerId() + "|" + bookingId + "|" + payment.getPaymentMethod() + "|" + totalPrice + "|" + formattedDate;
            bw.write(transactionDetails);
            System.lineSeparator();
            System.out.println("\n[Payment successful! Transaction ID: " + transactionId + "]");
        } catch (IOException e) {
            System.out.println("[Error saving transaction details: " + e.getMessage() + "]");
        }

        // Generate and display receipt
        generateReceipt(transactionId, payment.getPaymentMethod(), totalPrice);

        // Ask user to return to main menu or exit
        showPostCheckoutOptions();
    }
}

    private void generateReceipt(String transactionId, String paymentMethod, double totalPrice) {
        String receipt = "\n================================================\n" +
                        "||               PAYMENT RECEIPT              ||\n" +
                        "================================================\n" +
                        String.format("|| %-20s: %-20s ||\n", "Transaction ID", transactionId) +
                        String.format("|| %-20s: %-20s ||\n", "Customer ID", loggedInCustomer.getCustomerId()) +
                        String.format("|| %-20s: %-20s ||\n", "Customer Full Name", loggedInCustomer.getFullName()) +
                        String.format("|| %-20s: %-20s ||\n", "Payment Method", paymentMethod) +
                        String.format("|| %-20s: RM %-17.2f ||\n", "Total Price", totalPrice) +
                        String.format("|| %-20s: %-20s ||\n", "Date & Time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())) +
                        "================================================";

    System.out.println(receipt);
    }
    
    private String generateTransactionId() {
        String transactionId = "TXN" + transactionCounter;
        transactionCounter++;
        return transactionId;
    }

    public static void displayLoginRegisterMenu(){
        System.out.println("===============================================");
        System.out.println("||               Customer Menu                ||");
        System.out.println("===============================================");
        System.out.println("|| [1] Register                               ||");
        System.out.println("|| [2] Login                                  ||");
        System.out.println("|| [0] Exit                                   ||");
        System.out.println("===============================================");

    }

    //customer main menu
    public static void displayCustMainMenu(){
        System.out.println("================================================");
        System.out.println("||             Customer Main Menu             ||");
        System.out.println("================================================");
        System.out.println("|| [1] View Profile                           || ");
        System.out.println("|| [2] View Room Type                         || ");
        System.out.println("|| [3] View Room Availability                 || ");
        System.out.println("|| [4] Book a room                            || ");
        System.out.println("|| [5] View Booking History                   || ");
        System.out.println("|| [6] Cancel Booking                         || ");
        System.out.println("|| [7] Check-in                               || ");
        System.out.println("|| [8] Check-out                              || ");
        System.out.println("|| [9] Log Out                                || ");
        System.out.println("|| [0] Exit                                   || ");
        System.out.println("================================================");
    }

    public static void displayRoomType(){
        System.out.println("┌──────────────────────┬────────────┬────────────────────────────────────────────────────────────────────────────────────┬─────────────────┐");
        System.out.printf("| %-20s | %-10s | %-82s | %-15s |\n", "Room Type", "Price", "Description", "Capacity");
        System.out.println("├──────────────────────┼────────────┼────────────────────────────────────────────────────────────────────────────────────┼─────────────────┤");
        System.out.printf("| %-20s | RM %-7d | %-82s | %-15s |\n", "Standard Room", standardRoomPrice, "A simple room with essential amenities for solo travelers or couples.", "1 pax");
        System.out.println("├──────────────────────┼────────────┼────────────────────────────────────────────────────────────────────────────────────┼─────────────────┤");
        System.out.printf("| %-20s | RM %-7d | %-82s | %-15s |\n", "Deluxe Room", deluxeRoomPrice, "A more spacious and upgraded room with additional amenities.", "2 pax");
        System.out.println("├──────────────────────┼────────────┼────────────────────────────────────────────────────────────────────────────────────┼─────────────────┤");
        System.out.printf("| %-20s | RM %-7d | %-82s | %-15s |\n", "Family Room", familyRoomPrice, "A larger room with multiple beds, ideal for families or small groups.", "3 pax");
        System.out.println("├──────────────────────┼────────────┼────────────────────────────────────────────────────────────────────────────────────┼─────────────────┤");
        System.out.printf("| %-20s | RM %-7d | %-82s | %-15s |\n", "Suite", suitePrice, "A luxurious room with separate living and sleeping areas.", "5 pax");
        System.out.println("├──────────────────────┼────────────┼────────────────────────────────────────────────────────────────────────────────────┼─────────────────┤");
        System.out.printf("| %-20s | RM %-7d | %-82s | %-15s |\n", "Executive Room", executiveRoomPrice, "Designed for business travelers, featuring a workspace and premium amenities.", "2 pax");
        System.out.println("└──────────────────────┴────────────┴────────────────────────────────────────────────────────────────────────────────────┴─────────────────┘");
    }

    //modify profile
    public void displayModifyProfileMenu(){
        System.out.println("\n================================================");
        System.out.println("||              Modify Profile                ||");
        System.out.println("================================================");
        System.out.println("|| [1] Username                               ||");
        System.out.println("|| [2] Full Name                              ||");
        System.out.println("|| [3] Password                               ||");
        System.out.println("|| [4] Phone Number                           ||");
        System.out.println("|| [5] Email                                  ||");
        System.out.println("|| [0] Cancel                                 ||");
        System.out.println("================================================");
    }

    //payment selection
    public void displayPaymentMethod(){
        System.out.println("\n==============================================");
        System.out.println("||              Payment Method                ||");
        System.out.println("================================================");
        System.out.println("|| [1] TNG eWallet                            ||");
        System.out.println("|| [2] Credit Card                            ||");
        System.out.println("|| [3] Debit Card                             ||");
        System.out.println("|| [0] Cancel                                 ||");
        System.out.println("================================================");
        System.out.println("[Note: If wanna use cash to pay do go to counter]");
    }
    
    // clear screen
    // print ASCII escape code for clear screen
    public static void clearScreen() {
        System.out.println("\033c");
    }

    public static void waitInput(){
        Scanner sc = new Scanner(System.in);
        System.out.println("\n[Press [ENTER] to continue...]\n");
        sc.nextLine(); 
    }
}
