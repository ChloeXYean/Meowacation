import java.util.Scanner;

public class HotelManagerMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String staffID = Manager.getStaffID(); 
    
        while (true) {
            clear();
            System.out.println("\n=============================================");
            System.out.println("||          HOTEL MANAGEMENT SYSTEM        ||");
            System.out.println("=============================================");
            System.out.println("|| [1] Manage Room                         ||");
            System.out.println("|| [2] Manage Staff                        ||");
            System.out.println("|| [3] Manage Customer                     ||");
            System.out.println("|| [4] Generate Reports                    ||");
            System.out.println("|| [5] Payment                             ||");
            System.out.println("|| [6] Receptionist Interface              ||");    
            System.out.println("|| [7] Housekeeper Interface               ||");
            System.out.println("|| [8] Log Out                             ||");
            System.out.println("|| [0] Exit                                ||");
            System.out.println("=============================================");
            System.out.print("Please choose an action: ");
    
            String managerSelection = sc.nextLine();
            switch (managerSelection) {
                case "1":
                    clear();
                    RoomManagement.mainPage();
                    break;
                case "2":
                    clear();
                    StaffManagement.mainPage();
                    break;
                case "3":
                    clear();
                    CustomerManagement.mainPage();
                    break;
                case "4":
                    clear();
                    Reports.generateReports();
                    break;
                case "5":
                    clear();
                    PaymentManagement.mainPage();
                    break;
                case "6":
                    clear();
                    ReceiptionistMainMenu.main(args);
                    break;
                case "7":
                    clear();
                    HousekeeperMainMenu.main(args);
                    break;
                case "8":
                    System.out.println("Logging out...");
                    Manager.setStaffID(null); 
                    CustomerController cc = new CustomerController();
                    cc.logout(); 
                    return; 
                case "0":
                    System.out.println("[Exiting system...Bye Bye~]");
                    System.exit(0); 
                    break;
                default:
                    System.out.println("\nInvalid input. Please enter a valid option.\n");
            }
        }
    }

    public static void clear() {    
        System.out.println("\033c"); 
}
}