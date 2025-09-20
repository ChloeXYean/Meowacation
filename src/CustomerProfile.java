import java.io.*;
import java.util.*;
// import CustomerManagement.Customer; // Import the Customer class
//if i didint comment this, it will give error
public class CustomerProfile {
    Scanner sc = new Scanner(System.in);
    private List<Customer> customers; //List to hold customer data

    public CustomerProfile(){
        customers = readCustomersFromFile("customer.txt");
    }

    public List<Customer> readCustomersFromFile(String filename){
        List<Customer> customers = new ArrayList<>();

        try(BufferedReader br = new BufferedReader(new FileReader(filename))){
            String line;
            while((line=br.readLine()) != null){
                customers.add(new Customer(line));
            }
        }catch(IOException e){
            e.printStackTrace();
        }
        return customers;
    }

    // Method to display customer profile based on customer ID
    public void displayCustomerProfile(String customerId) {
        Customer customer = findCustomerById(customerId);

        if (customer != null) {
            ReceiptionistMainMenu.clearScreen();
            System.out.println("\n===============================================");
            System.out.println("||              CUSTOMER PROFILE             ||");
            System.out.println("===============================================");
            System.out.printf("|| %-15s : %-23s ||\n", "Customer ID", customer.getCustomerId());
            System.out.printf("|| %-15s : %-23s ||\n", "Username", customer.getUsername());
            System.out.printf("|| %-15s : %-23s ||\n", "Full Name", customer.getFullName());
            System.out.printf("|| %-15s : %-23s ||\n", "Phone Number", customer.getPhoneNo());
            System.out.printf("|| %-15s : %-23s ||\n", "Email", customer.getEmail());
            System.out.println("===============================================");
        } else {
            System.out.println("\n[Customer not found. Please try again with a valid ID]");
        }
    }

        // Method to search for a customer by ID
        public Customer findCustomerById(String customerId) {
            for (Customer customer : customers) {
                if (customer.getCustomerId().equals(customerId)) {
                    return customer;
                }
            }
            return null;  // Customer not found
        }

        // Method for receptionist to enter customer ID and view profile
        //call this
        public void viewProfileForReceptionist() {
            int promptSelection;
            System.out.print("\033c");
            System.out.println("======================================");
            System.out.println("||       VIEW CUSTOMER PROFILE      ||");
            System.out.println("======================================");
        
            do {
                System.out.println("\n[1] Search by customer ID\n[2] Return to Main Menu \n[0] Exit");
                System.out.print("Enter your selection: ");
        
                // Validate input
                while (!sc.hasNextInt()) {
                    System.out.println("\nInvalid input. Please enter a number within 1 or 0\n");
                    System.out.print("Enter your selection: ");
                    sc.next(); // Clear invalid input
                }
        
                promptSelection = sc.nextInt();
                sc.nextLine(); // Consume the newline
        
                if (promptSelection == 1) {
                    System.out.print("\nEnter Customer ID: ");
                    String customerId = sc.nextLine().toUpperCase().trim();
                    displayCustomerProfile(customerId);
                } else if (promptSelection == 0) {
                    System.out.println("Exiting.....");
                } else if(promptSelection == 2){
                    ReceiptionistMainMenu.main(null);
                }else{
                    System.out.println("\nERROR: Please enter a valid number (1 or 0).");
                }
            } while (promptSelection != 0);
        }
}
