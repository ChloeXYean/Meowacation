import java.util.Scanner;

public class HotelMainMenu {
    public static void main(String[] args) {
        HotelMainMenu menu = new HotelMainMenu();
        menu.runRegisterLoginMenu(); // Start the program with the Register/Login menu
    }

    public void userLogin() {
        CustomerController customerController = new CustomerController();
        Scanner sc = new Scanner(System.in);
        boolean continueLooping = true;
    
        do {
            CustomerController.clearScreen();
            displayHotelMenu();
            CustomerController.clearScreen();
            System.out.println("\n======================================================================");
            System.out.println("||                       LOGIN TO YOUR ACCOUNT                      ||");
            System.out.println("======================================================================");
            System.out.print("Enter your username or ID (or type 'back' to return to the menu): ");
            String userLoginInput = sc.nextLine().trim();
    
            if (userLoginInput.equalsIgnoreCase("BACK")) {
                System.out.println("\n[Returning to Hotel Main Menu...]\n");
                runRegisterLoginMenu();
                return;
            }
    
            System.out.print("Enter Your Password: ");
            String password = sc.nextLine().trim();
            System.out.println("======================================================================");
    
            if (userLoginInput.isEmpty() || password.isEmpty()) {
                System.out.println("\n[ERROR: Username/ID and password cannot be empty. Please try again.]\n");
                enterToContinue();
                continue; // Restart the loop
            }
    
            // Check if the input is a customer username or ID
            if (userLoginInput.toLowerCase().startsWith("c")) {
                // Treat as customer ID
                Customer customer = findCustomerByUsernameOrId(userLoginInput);
                if (customer == null) {
                    System.out.println("\n[ERROR: Customer username or ID not found. Please try again.]\n");
                    enterToContinue();
                    continue; // Restart the loop
                }
    
                if (password.equals(customer.getPassword())) {
                    System.out.println("\n[Login Successful! Welcome to MEOWACATION!]\n");
                    customerController.setLoggedInCustomer(customer);
                    enterToContinue();
                    CustomerController.clearScreen();
                    System.out.println("[Welcome to MEOWCATION HOTEL!]");
                    customerController.runCustMainMenu();
                } else {
                    System.out.println("\n[ERROR: Invalid password. Access denied.]\n");
                    enterToContinue();
                    continue; // Restart the loop
                }
    
            } else if (userLoginInput.toLowerCase().startsWith("m") || userLoginInput.toLowerCase().startsWith("r") || userLoginInput.toLowerCase().startsWith("h")) {
                // Treat as staff ID
                Staff staff = findStaffById(userLoginInput);
                if (staff == null) {
                    System.out.println("\n[ERROR: Staff ID not found. Please try again.]\n");
                    enterToContinue();
                    continue; // Restart the loop
                }
    
                if (password.equals("1234567890")) {
                    System.out.println("\n[Login Successful! Welcome, staff member!]\n");
                    enterToContinue();
                    switch (userLoginInput.toLowerCase().charAt(0)) {
                        case 'm':
                            CustomerController.clearScreen();
                            System.out.println("[Welcome to MEOWCATION HOTEL Management System, " + staff.getName() + "!]");
                            Manager.setStaffID(userLoginInput);
                            HotelManagerMain.main(null);
                            break;
                        case 'r':
                            CustomerController.clearScreen();
                            System.out.println("[Welcome to MEOWCATION HOTEL Receptionist System, " + staff.getName() + "!]");
                            Manager.setStaffID(userLoginInput);
                            ReceiptionistMainMenu.main(null);
                            break;
                        case 'h':
                            CustomerController.clearScreen();
                            System.out.println("[Welcome to MEOWCATION HOTEL Housekeeper System, " + staff.getName() + "!]");
                            Manager.setStaffID(userLoginInput);
                            HousekeeperMainMenu.main(null);
                            break;
                        default:
                            System.out.println("\n[ERROR: Invalid Staff ID prefix. Access denied.]\n");
                            enterToContinue();
                            continue; // Restart the loop
                    }
                } else {
                    System.out.println("\n[ERROR: Invalid password. Access denied.]\n");
                    enterToContinue();
                    continue; // Restart the loop
                }
    
            } else {
                // Treat as customer username
                Customer customer = findCustomerByUsernameOrId(userLoginInput);
                if (customer == null) {
                    System.out.println("\n[ERROR: Customer username not found. Please try again.]\n");
                    enterToContinue();
                    continue; // Restart the loop
                }
    
                if (password.equals(customer.getPassword())) {
                    System.out.println("\n[Login Successful! Welcome, valued customer!]\n");
                    customerController.setLoggedInCustomer(customer);
                    enterToContinue();
                    CustomerController.clearScreen();
                    System.out.println("[Welcome to MEOWCATION HOTEL, " + customer.getUsername() + "!]");
                    customerController.runCustMainMenu();
                } else {
                    System.out.println("\n[ERROR: Invalid password. Access denied.]\n");
                    enterToContinue();
                    continue; // Restart the loop
                }
            }
    
        } while (continueLooping);
    }

    // Helper method to find a customer by username or ID
    private Customer findCustomerByUsernameOrId(String input) {
        for (Customer customer : CustomerManagement.readCustomerFile()) {
            if (customer.getCustomerId().equalsIgnoreCase(input) || customer.getUsername().equalsIgnoreCase(input)) {
                return customer;
            }
        }
        return null;
    }

    public void runRegisterLoginMenu() {
        Scanner sc = new Scanner(System.in);
        CustomerController customerController = new CustomerController();
        boolean continueLooping = true;

        while (continueLooping) {
            CustomerController.clearScreen();
            displayHotelMenu(); // Display the menu
            System.out.print("Please choose an option: ");

            if (sc.hasNextInt()) { // Validate if the input is an integer
                int choice = sc.nextInt(); // Read user input
                sc.nextLine(); // Consume the newline character

                switch (choice) {
                    case 1: // Register
                        CustomerController.clearScreen();
                        System.out.println("\n[Registration selected]\n");
                        customerController.custRegister(); // Assuming this method handles customer registration
                        enterToContinue();
                        userLogin();
                        break;

                    case 2: // Login
                        CustomerController.clearScreen();
                        System.out.println("\n[Login selected]\n");
                        userLogin(); // Call the existing userLogin method
                        break;

                    case 0: // Exit
                        System.out.println("\n[Goodbye! Thanks for using our system!]\n");
                        continueLooping = false;
                        break;

                    default:
                        System.out.println("\n[Invalid choice. Please enter a valid option.]\n");
                        enterToContinue();
                        break;
                }
            } else {
                System.out.println("\n[Invalid input. Please enter a valid number.]\n");
                sc.nextLine(); // Clear the invalid input
                enterToContinue();
            }
        }

        //sc.close(); // Close the scanner when exiting the loop
    }

    public void displayHotelMenu() {
        System.out.println(
            "___  ___ _____ _____  _    _  ___  _____   ___ _____ _____ _____ _   _  \n" +
            "|  \\/  ||  ___|  _  || |  | |/ _ \\/  __ \\/ _ \\_   _|_   _|  _  | \\ | | \n" +
            "| .  . || |__ | | | || |  | / /_\\ \\ /  \\/ /_\\ \\| |   | | | | | |  \\| | \n" +
            "| |\\/| ||  __|| | | || |/\\| |  _  | |    |  _  | |   | | | | | | . ` | \n" +
            "| |  | || |___\\ \\_/ /\\  /\\  / | | | \\__/\\| | | | |  _| |_\\ \\_/ / |\\  | \n" +
            "\\_|  |_\\/____/ \\___/  \\/  \\/\\_| |_\\/____/\\_| |_\\/_/ \\___/ \\___/\\_| \\_/ \n");

        System.out.println("===============================================================");
        System.out.println("||                WELCOME TO MEOWACATION HOTEL               ||");
        System.out.println("===============================================================");
        System.out.println("|| [1] Register                                              ||");
        System.out.println("|| [2] Login                                                 ||");
        System.out.println("|| [0] Exit                                                  ||");
        System.out.println("===============================================================");
    }

    public static void enterToContinue() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n[Press [ENTER] to continue...]");
        sc.nextLine();
    }

    public static Customer findCustomerById(String inputId) {
        for (Customer customer : CustomerManagement.readCustomerFile()) {
            if (customer.getCustomerId().equalsIgnoreCase(inputId)) {
                return customer;
            }
        }
        return null;
    }

    public static Staff findStaffById(String inputId) {
        for (Staff staff : StaffManagement.readStaffFile()) {
            if (staff.getId().equalsIgnoreCase(inputId)) {
                return staff;
            }
        }
        return null;
    }
}