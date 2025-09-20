import java.io.*;
import java.util.*;

public class CustomerManagement {

    public static ArrayList<Customer> customers = new ArrayList<>();
    private static final String CUSTOMER_FILE = "customer.txt";

    public static void mainPage() {
        customers = readCustomerFile();
        Scanner sc = new Scanner(System.in);
        int action = -1;

        while (action != 0) {
            clear();
            System.out.println("\n========================================================");
            System.out.println("||           HOTEL CUSTOMER MANAGEMENT SYSTEM         ||");
            System.out.println("========================================================");
            System.out.println("|| Please select an option:                           ||");
            System.out.println("|| [1] Add New Customer                               ||");
            System.out.println("|| [2] Edit Customer                                  ||");
            System.out.println("|| [3] Delete Customer                                ||");
            System.out.println("|| [4] Search Customer                                ||");
            System.out.println("|| [0] Back to Main Menu                              ||");
            System.out.println("========================================================");
            System.out.print("Please choose an action (0-4): ");

            try {
                if (sc.hasNextInt()) {
                    action = sc.nextInt();
                    sc.nextLine();

                    switch (action) {
                        case 1:
                            addNewCustomer(customers);
                            break;
                        case 2:
                            editCustomer(customers);
                            break;
                        case 3:
                            deleteCustomer(customers);
                            break;
                        case 4:
                            showCustomer(customers);
                            break;
                        case 0:
                            clear();
                            System.out.println("\nReturning to previous menu...");
                            return;
                        default:
                            errorMessageNumber("Invalid choice. Please enter a number between 0 and 4.");
                            System.out.println("Press [ENTER] to continue..");
                            sc.nextLine();
                            break;
                    }
                } else {
                    errorMessageNumber("Invalid input. Please enter a number.");
                    sc.next();
                    sc.nextLine();
                    System.out.println("Press [ENTER] to continue..");
                    sc.nextLine();
                }
            } catch (InputMismatchException e) {
                errorMessageNumber("Invalid input format. Please enter an integer number.");
                sc.nextLine();
                System.out.println("Press [ENTER] to continue..");
                sc.nextLine();
            }
        }
    }

    public static void addNewCustomer(ArrayList<Customer> currentCustomerList) {
        clear();
        System.out.println("\n==================================================================");
        System.out.println("||                      ADD CUSTOMER SYSTEM                     ||");
        System.out.println("==================================================================");
        Scanner sc = new Scanner(System.in);
        boolean detailsConfirm = false;
        String customerId = "";
        String username, fullName, password, phoneNo, email;

        do {
            System.out.println("\nPlease fill in the details below:");
            System.out.println("Customer ID will be auto-generated.");
            System.out.println("------------------------------------------------------------------");

            while (true) {
                System.out.print("Customer Username: ");
                username = sc.nextLine().trim();
                if (username.isEmpty()) {
                    errorMessageBlank();
                } else if (username.contains("|")) {
                    System.out.println("\nError: Username cannot contain the '|' character. Please try again.");
                } else {
                    boolean exists = false;
                    for (Customer cust : currentCustomerList) {
                        if (cust.getUsername().equalsIgnoreCase(username)) {
                            exists = true;
                            break;
                        }
                    }
                    if (exists) {
                        System.out.println("\nError: Username '" + username + "' already exists. Please choose another.");
                    } else {
                        break;
                    }
                }
            }

            while (true) {
                System.out.print("Customer Full Name: ");
                fullName = sc.nextLine().trim();
                if (fullName.isEmpty()) {
                    errorMessageBlank();
                } else if (fullName.contains("|")) {
                    System.out.println("\nError: Full Name cannot contain the '|' character. Please try again.");
                } else {
                    break;
                }
            }

            while (true) {
                System.out.print("Password (min 6 chars, at least 1 uppercase): ");
                password = sc.nextLine().trim();
                if (password.isEmpty()) {
                    errorMessageBlank();
                } else if (password.length() < 6 || !password.matches(".*[A-Z].*")) {
                    System.out.println("\nError: Password must be at least 6 characters long and contain at least one uppercase letter.");
                } else {
                    break;
                }
            }

            while (true) {
                System.out.print("Phone number (e.g. 0123456789): ");
                phoneNo = sc.nextLine().trim();
                if (phoneNo.length() == 10 && phoneNo.matches("\\d+")) {
                    break;
                } else {
                    System.out.println("\nError: Invalid phone number format. Please enter exactly 10 digits.");
                }
            }

            while (true) {
                System.out.print("Email (e.g. user@example.com): ");
                email = sc.nextLine().trim();
                if (email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$")) {
                    break;
                } else {
                    System.out.println("\nError: Invalid email format. Please enter again (e.g. user@example.com).");
                }
            }

            int highestCustNum = 0;
            String prefix = "CUST";
            for (Customer customer : currentCustomerList) {
                if (customer.getCustomerId() != null && customer.getCustomerId().startsWith(prefix)) {
                    try {
                        if (customer.getCustomerId().length() > prefix.length()) {
                            String numberPart = customer.getCustomerId().substring(prefix.length());
                            int currentIdNum = Integer.parseInt(numberPart);
                            if (currentIdNum > highestCustNum) {
                                highestCustNum = currentIdNum;
                            }
                        }
                    } catch (NumberFormatException | IndexOutOfBoundsException e) {
                        System.err.println("Warning: Skipping customer with unexpected ID format: " + customer.getCustomerId());
                    }
                }
            }
            int nextCustIdNum = highestCustNum + 1;
            customerId = prefix + nextCustIdNum;

            clear();
            System.out.println("\n==================================================================");
            System.out.println("||                 CONFIRM CUSTOMER DETAILS                     ||");
            System.out.println("==================================================================");
            System.out.printf("|| %-15s: %-43s ||\n", "Customer ID", customerId);
            System.out.printf("|| %-15s: %-43s ||\n", "Username", username);
            System.out.printf("|| %-15s: %-43s ||\n", "Full Name", fullName);
            System.out.printf("|| %-15s: %-43s ||\n", "Password", "[Set]");
            System.out.printf("|| %-15s: %-43s ||\n", "Phone Number", phoneNo);
            System.out.printf("|| %-15s: %-43s ||\n", "Email", email);
            System.out.println("==================================================================");

            if (confirmAction(sc, "\nConfirm the details above are correct? (yes/no): ")) {
                detailsConfirm = true;
                break;
            } else {
                System.out.print("\nDetails not confirmed. Re-enter information? (yes to re-enter, no to cancel): ");
                if (!confirmAction(sc, "")) {
                    System.out.println("\nAdd new customer cancelled.");
                    return;
                } else {
                    clear();
                    System.out.println("\n==================================================================");
                    System.out.println("||                  RE-ENTER CUSTOMER DETAILS                   ||");
                    System.out.println("==================================================================");
                }
            }
        } while (!detailsConfirm);

        Customer newCustomer = new Customer(customerId, username, fullName, password, phoneNo, email);
        currentCustomerList.add(newCustomer);
        writeCustomerFile(currentCustomerList, CUSTOMER_FILE);
        System.out.println("\nCustomer [" + fullName + "] added successfully with ID: " + customerId);
        System.out.println("\nPress [ENTER] to continue...");
        sc.nextLine();
    }

    public static void showCustomer(ArrayList<Customer> customerList) {
        clear();
        Scanner sc = new Scanner(System.in);
        int searchOption = -1;

        Map<Integer, String> searchChoices = new HashMap<>();
        searchChoices.put(1, "Customer ID");
        searchChoices.put(2, "Username");
        searchChoices.put(3, "Full Name");
        searchChoices.put(4, "Phone Number");
        searchChoices.put(5, "Email");

        while (true) {
            System.out.println("\n==================================================================");
            System.out.println("||                     SEARCH CUSTOMER SYSTEM                   ||");
            System.out.println("==================================================================");
            System.out.println("|| Search by:                                                 ||");
            for (Map.Entry<Integer, String> entry : searchChoices.entrySet()) {
                System.out.printf("|| [%d] %-54s ||\n", entry.getKey(), entry.getValue());
            }
            System.out.println("|| [0] Back to Customer Management Menu                       ||");
            System.out.println("==================================================================");
            System.out.print("Please choose an option (0-5): ");

            try {
                if (sc.hasNextInt()) {
                    searchOption = sc.nextInt();
                    sc.nextLine();

                    if (searchOption == 0) {
                        System.out.println("\nReturning to Customer Management Menu...");
                        return;
                    }

                    if (!searchChoices.containsKey(searchOption)) {
                        errorMessageNumber("Invalid choice. Please select a valid option (0-5).");
                        continue;
                    }

                    System.out.print("Enter the value for " + searchChoices.get(searchOption) + ": ");
                    String searchValue = sc.nextLine().trim();
                    if (searchValue.isEmpty()) {
                        errorMessageBlank();
                        continue;
                    }

                    ArrayList<Customer> matchedCustomers = searchCustomerByAttributes(customerList, searchOption, searchValue);

                    clear();
                    System.out.println("\n======================= SEARCH RESULTS =======================");
                    if (matchedCustomers.isEmpty()) {
                        System.out.println("No customers found matching '" + searchValue + "' for " + searchChoices.get(searchOption) + ".");
                    } else {
                        System.out.println("Found " + matchedCustomers.size() + " customer(s):");
                        for (Customer cust : matchedCustomers) {
                            displayCustomerDetails(cust);
                        }
                    }
                    System.out.println("============================================================");

                } else {
                    errorMessageNumber("Invalid input. Please enter a number.");
                    sc.next();
                    sc.nextLine();
                    continue;
                }
            } catch (InputMismatchException e) {
                errorMessageNumber("Invalid input format.");
                sc.nextLine();
                continue;
            }

            System.out.print("\nSearch again? (yes/no): ");
            if (!confirmAction(sc, "")) {
                System.out.println("\nReturning to Customer Management Menu...");
                return;
            }
            clear();
        }
    }

    public static void deleteCustomer(ArrayList<Customer> currentCustomers) {
        clear();
        Scanner sc = new Scanner(System.in);
        System.out.println("\n==================================================================");
        System.out.println("||                     DELETE CUSTOMER SYSTEM                   ||");
        System.out.println("==================================================================");

        if (currentCustomers == null || currentCustomers.isEmpty()) {
            System.out.println("\nNo customers available to delete.");
            System.out.println("\nPress [ENTER] to return to the main menu...");
            sc.nextLine();
            return;
        }

        while (true) {
            System.out.print("\nPlease enter the Customer ID to delete (e.g., CUST1) (or type 'exit' to cancel): ");
            String idToDelete = sc.nextLine().trim();

            if (idToDelete.equalsIgnoreCase("exit")) {
                System.out.println("\nDelete customer operation cancelled.");
                clear();
                return;
            }
            if (idToDelete.isEmpty()) {
                errorMessageBlank();
                continue;
            }

            Customer custToDelete = null;
            int custIndex = -1;

            for (int i = 0; i < currentCustomers.size(); i++) {
                Customer currentCust = currentCustomers.get(i);
                if (currentCust != null && idToDelete.equalsIgnoreCase(currentCust.getCustomerId())) {
                    custToDelete = currentCust;
                    custIndex = i;
                    break;
                }
            }

            if (custToDelete != null) {
                System.out.println("\nCustomer Found:");
                displayCustomerDetails(custToDelete);

                if (confirmAction(sc, "\nConfirm to delete this customer permanently? (yes/no): ")) {
                    currentCustomers.remove(custIndex);
                    System.out.println("\nCustomer with ID '" + idToDelete + "' (" + custToDelete.getUsername() + ") has been deleted.");
                    writeCustomerFile(currentCustomers, CUSTOMER_FILE);
                    break;
                } else {
                    System.out.println("\nDeletion cancelled for Customer ID '" + idToDelete + "'.");
                    break;
                }
            } else {
                System.out.println("\nCustomer with ID '" + idToDelete + "' not found. Please try again.");
            }
        }

        System.out.println("\nPress [ENTER] to continue...");
        sc.nextLine();
    }

    public static void editCustomer(ArrayList<Customer> customerList) {
        clear();
        Scanner sc = new Scanner(System.in);
        boolean searchAgain = true;

        while (searchAgain) {
            System.out.println("\n==================================================================");
            System.out.println("||                      EDIT CUSTOMER SYSTEM                    ||");
            System.out.println("==================================================================");
            System.out.print("\nEnter Customer ID to edit (e.g., CUST1) (or type 'exit' to return): ");
            String inputId = sc.nextLine().trim();

            if (inputId.equalsIgnoreCase("exit")) {
                searchAgain = false;
                break;
            }
            if (inputId.isEmpty()) {
                errorMessageBlank();
                continue;
            }

            Customer customerToEdit = null;
            for (Customer customer : customerList) {
                if (customer.getCustomerId().equalsIgnoreCase(inputId)) {
                    customerToEdit = customer;
                    break;
                }
            }

            if (customerToEdit != null) {
                System.out.println("\nCustomer found:");
                displayCustomerDetails(customerToEdit);
                editCustomerDetails(customerToEdit);
            } else {
                System.out.println("\nNo customer found with ID '" + inputId + "'.");
            }

            System.out.print("\nSearch for another customer to edit? (yes/no): ");
            if (!confirmAction(sc, "")) {
                searchAgain = false;
                clear();
            }
            clear();
        }
        System.out.println("\nReturning to Customer Management Menu...");
    }

    public static void editCustomerDetails(Customer customer) {
        Scanner sc = new Scanner(System.in);
        boolean continueEditing = true;

        while (continueEditing) {
            clear();
            System.out.println("\n==================================================================");
            System.out.println("||                     EDITING CUSTOMER:                        ||");
            System.out.println("==================================================================");
            System.out.println("\nCurrent Details for Customer: " + customer.getCustomerId());
            displayCustomerDetails(customer);

            System.out.println("\nWhich detail(s) do you want to edit?");
            System.out.println("[1] Username");
            System.out.println("[2] Full Name");
            System.out.println("[3] Password");
            System.out.println("[4] Phone Number");
            System.out.println("[5] Email");
            System.out.println("[0] Finish Editing This Customer");
            System.out.print("Enter choice(s) separated by commas (e.g., 1,3,5 or 0 to finish): ");

            String inputChoices = sc.nextLine().trim();
            boolean changesMadeThisRound = false;

            if (inputChoices.equals("0")) {
                continueEditing = false;
                break;
            }

            Set<Integer> choicesToProcess = new HashSet<>();
            boolean validInput = true;

            if (!inputChoices.isEmpty()) {
                String[] options = inputChoices.split(",");
                for (String option : options) {
                    try {
                        int choice = Integer.parseInt(option.trim());
                        if (choice >= 1 && choice <= 5) {
                            choicesToProcess.add(choice);
                        } else {
                            errorMessageNumber("Choice '" + choice + "' is out of range (1-5).");
                            validInput = false;
                            break;
                        }
                    } catch (NumberFormatException e) {
                        errorMessageNumber("Invalid input '" + option.trim() + "'. Please enter numbers only.");
                        validInput = false;
                        break;
                    }
                }
            } else {
                errorMessageBlank();
                validInput = false;
            }

            if (!validInput || choicesToProcess.isEmpty()) {
                System.out.println("\nPress [ENTER] to try again...");
                sc.nextLine();
                continue;
            }

            List<Integer> sortedChoices = new ArrayList<>(choicesToProcess);
            Collections.sort(sortedChoices);

            for (int choice : sortedChoices) {
                String newValue = "";
                boolean changed = false;

                switch (choice) {
                    case 1: // Edit Username
                        System.out.println("\n------------------ Edit Username ------------------");
                        System.out.print("Enter new Username: ");
                        newValue = sc.nextLine().trim();
                        if (newValue.isEmpty()) {
                            errorMessageBlank();
                        } else if (newValue.contains("|")) {
                            System.out.println("\nError: Username cannot contain '|'.");
                        } else {
                            boolean exists = false;
                            for (Customer c : customers) {
                                if (c.getUsername().equalsIgnoreCase(newValue) && !c.getCustomerId().equals(customer.getCustomerId())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (exists) {
                                System.out.println("\nError: Username '" + newValue + "' already exists.");
                            } else if (confirmAction(sc, "Confirm change Username to '" + newValue + "'? (yes/no): ")) {
                                customer.setUsername(newValue);
                                changed = true;
                            }
                        }
                        break;

                    case 2: // Edit Full Name
                        System.out.println("\n------------------ Edit Full Name ------------------");

                        System.out.print("Enter new Full Name: ");
                        newValue = sc.nextLine().trim();
                        if (newValue.isEmpty()) {
                            errorMessageBlank();
                        } else if (newValue.contains("|")) {
                            System.out.println("\nError: Full Name cannot contain '|'.");
                        } else if (confirmAction(sc, "Confirm change Full Name to '" + newValue + "'?(yes/no): ")) {
                            customer.setFullName(newValue);
                            changed = true;
                        }
                        break;
                        case 3: // Edit Password
                        System.out.println("\n------------------ Edit Password ------------------");
                        while (true) {
                            System.out.print("Enter new Password (min 6 chars, 1 uppercase): ");
                            newValue = sc.nextLine().trim();
                            if (newValue.isEmpty()) {
                                errorMessageBlank();
                            } else if (newValue.length() < 6 || !newValue.matches(".*[A-Z].*")) {
                                System.out.println("\nError: Password must be at least 6 characters long and contain at least one uppercase letter.");
                            } else if (confirmAction(sc, "Confirm change Password?(yes/no): ")) {
                                customer.setPassword(newValue);
                                changed = true;
                                break; // Exit the loop after successful confirmation
                            } else {
                                System.out.println("\nPassword change cancelled. Proceeding to the next option...");
                                break; // Exit the loop if the user cancels
                            }
                        }
                        break;
                    
                    case 4: // Edit Phone Number
                        System.out.println("\n------------------ Edit Phone Number ------------------");
                        while (true) {
                            System.out.print("Enter new Phone Number (e.g. 0123456789): ");
                            newValue = sc.nextLine().trim();
                            if (newValue.length() == 10 && newValue.matches("\\d+")) {
                                if (confirmAction(sc, "Confirm change Phone Number to '" + newValue + "'?(yes/no): ")) {
                                    customer.setPhoneNo(newValue);
                                    changed = true;
                                    break; // Exit the loop after successful confirmation
                                } else {
                                    System.out.println("\nPhone number change cancelled. Proceeding to the next option...");
                                    break; // Exit the loop if the user cancels
                                }
                            } else {
                                System.out.println("\nError: Invalid phone number format. Please enter exactly 10 digits.");
                            }
                        }
                        break;
                    
                    case 5: // Edit Email
                        System.out.println("\n------------------ Edit Email ------------------");
                        while (true) {
                            System.out.print("Enter new Email (e.g. user@example.com): ");
                            newValue = sc.nextLine().trim();
                            if (newValue.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$")) {
                                if (confirmAction(sc, "Confirm change Email to '" + newValue + "'?(yes/no): ")) {
                                    customer.setEmail(newValue);
                                    changed = true;
                                    break; // Exit the loop after successful confirmation
                                } else {
                                    System.out.println("\nEmail change cancelled. Proceeding to the next option...");
                                    break; // Exit the loop if the user cancels
                                }
                            } else {
                                System.out.println("\nError: Invalid email format. Please enter again (e.g. user@example.com).");
                            }
                        }
                        break;
                    default:
                        errorMessageNumber("Invalid choice. Please enter a number between 0 and 5.");
                        break;
                }

                if (changed) {
                    System.out.println("-> Detail updated successfully!");
                    changesMadeThisRound = true;
                } else {
                    System.out.println("-> No changes made for this field.");
                }

                // Refresh and display updated details
                clear();
                System.out.println("\n==================================================================");
                System.out.println("||                     EDITING CUSTOMER:                        ||");
                System.out.println("==================================================================");
                System.out.println("\nCurrent Details for Customer: " + customer.getCustomerId());
                displayCustomerDetails(customer);
            }

            if (changesMadeThisRound) {
                writeCustomerFile(customers, CUSTOMER_FILE);
                System.out.println("\nAll selected changes saved.");
            }

            System.out.println("\nPress [ENTER] to continue editing this customer or choose '0' to finish...");
            sc.nextLine();
        }

        System.out.println("\nFinished editing Customer ID: " + customer.getCustomerId());
    }

    public static ArrayList<Customer> searchCustomerByAttributes(ArrayList<Customer> customerList, int option, String value) {
        ArrayList<Customer> matchedCustomers = new ArrayList<>();
        if (customerList == null || value == null || value.trim().isEmpty()) {
            return matchedCustomers;
        }
        String lowerCaseValue = value.toLowerCase();

        for (Customer customer : customerList) {
            if (customer == null) {
                continue;
            }

            boolean match = false;
            switch (option) {
                case 1:
                    match = customer.getCustomerId() != null && customer.getCustomerId().equalsIgnoreCase(value);
                    break;
                case 2:
                    match = customer.getUsername() != null && customer.getUsername().equalsIgnoreCase(value);
                    break;
                case 3:
                    match = customer.getFullName() != null && customer.getFullName().toLowerCase().contains(lowerCaseValue);
                    break;
                case 4:
                    match = customer.getPhoneNo() != null && customer.getPhoneNo().equals(value);
                    break;
                case 5:
                    match = customer.getEmail() != null && customer.getEmail().equalsIgnoreCase(value);
                    break;
                default:
                    System.err.println("Warning: Invalid search option passed to searchCustomerByAttributes: " + option);
                    return new ArrayList<>();
            }

            if (match) {
                matchedCustomers.add(customer);
            }
        }
        return matchedCustomers;
    }

    public static void displayCustomerDetails(Customer customer) {
        if (customer == null) {
            System.out.println("Cannot display details for null customer.");
            return;
        }
        System.out.println("\n------------------------------------------------------------------");
        System.out.printf(" Customer ID : %s\n", customer.getCustomerId());
        System.out.printf(" Username    : %s\n", customer.getUsername());
        System.out.printf(" Full Name   : %s\n", customer.getFullName());
        System.out.printf(" Password    : [Set]\n");
        System.out.printf(" Phone No    : %s\n", customer.getPhoneNo());
        System.out.printf(" Email       : %s\n", customer.getEmail());
        System.out.println("------------------------------------------------------------------");
    }

    public static ArrayList<Customer> readCustomerFile() {
        File customerFile = new File(CUSTOMER_FILE);
        ArrayList<Customer> customerList = new ArrayList<>();

        if (!customerFile.exists()) {
            System.out.println("\nWarning: Customer file '" + CUSTOMER_FILE + "' not found. Starting with an empty list.");
            try {
                if (customerFile.createNewFile()) {
                    System.out.println("Created new customer file: " + CUSTOMER_FILE);
                }
            } catch (IOException e) {
                System.err.println("Error: Could not create customer file: " + e.getMessage());
            }
            return customerList;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(customerFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|");
                if (parts.length == 6) {
                    String custId = parts[0].trim();
                    String username = parts[1].trim();
                    String fullname = parts[2].trim();
                    String password = parts[3].trim();
                    String phoneNo = parts[4].trim();
                    String email = parts[5].trim();

                    if (custId.isEmpty() || username.isEmpty() || fullname.isEmpty() || password.isEmpty() || phoneNo.isEmpty() || email.isEmpty()) {
                        System.err.println("Warning: Skipping line " + lineNumber + " due to missing data in customer file.");
                        continue;
                    }

                    Customer readCustomer = new Customer(custId, username, fullname, password, phoneNo, email);
                    customerList.add(readCustomer);
                } else {
                    System.err.println("Warning: Skipping invalid data format on line " + lineNumber + " in customer file. Expected 6 fields, found " + parts.length + ".");
                    System.err.println("   Line content: " + line);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: Customer file '" + CUSTOMER_FILE + "' not found during read: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error reading customer file '" + CUSTOMER_FILE + "': " + e.getMessage());
        }
        return customerList;
    }

    public static void writeCustomerFile(ArrayList<Customer> customerList, String filename) {
        File customerFile = new File(filename);

        if (customerList == null) {
            System.err.println("Error: Cannot write a null customer list to file.");
            return;
        }

        try (FileWriter fileWriter = new FileWriter(customerFile, false); BufferedWriter bufferedWriter = new BufferedWriter(fileWriter)) {

            for (Customer customer : customerList) {
                if (customer == null) {
                    System.err.println("Warning: Skipping null customer object during write.");
                    continue;
                }
                bufferedWriter.write(customer.toString());
                bufferedWriter.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to customer file '" + filename + "': " + e.getMessage());
        }
    }

    private static boolean confirmAction(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String confirmation = scanner.nextLine().trim().toLowerCase();
            if (confirmation.equals("yes")) {
                return true;
            }
            if (confirmation.equals("no")) {
                return false;
            }
            errorMessageWord("Invalid input. Please enter 'yes' or 'no'.");
        }
    }

    public static void errorMessageNumber(String message) {
        System.out.println("\n===================================");
        System.out.println("Error: " + message);
        System.out.println("===================================");
    }

    public static void errorMessageWord(String message) {
        System.out.println("\n===================================");
        System.out.println("Error: " + message);
        System.out.println("===================================");
    }

    public static void errorMessageBlank() {
        System.out.println("\n===================================");
        System.out.println("Error: Input cannot be empty. Please try again.");
        System.out.println("===================================");
    }

    public static void clear() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
