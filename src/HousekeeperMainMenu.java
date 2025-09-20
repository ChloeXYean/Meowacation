import java.util.Scanner;

public class HousekeeperMainMenu {
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        String staffID = Manager.getStaffID();
    
        int choice;
        do {
            System.out.println("\n=========================================");
            System.out.println("||        Housekeeping Main menu       ||");
            System.out.println("=========================================");
            System.out.println("|| [1] Cleaning                        ||");
            System.out.println("|| [2] Lost Item                       ||");
            System.out.println("|| [3] Room Service Request            ||");
            System.out.println("|| [4] Log Out                         ||");
            if (staffID.startsWith("M")) { // Only show this option for managers
                System.out.println("|| [5] Return to Manager Menu          ||");
            }
            System.out.println("|| [0] Exit                            ||");
            System.out.println("=========================================");
            System.out.print("Enter an option: ");
    
            try {
                choice = sc.nextInt();
                switch (choice) {
                    case 1:
                        HousekeeperMainMenu.clearScreen();
                        Menu_Cleaning();
                        break;
                    case 2:
                        HousekeeperMainMenu.clearScreen();
                        Menu_LostItem();
                        break;
                    case 3:
                        HousekeeperMainMenu.clearScreen();
                        Menu_RoomServiceRequest();
                        break;
                    case 4:
                        System.out.println("[Logging out...]");
                        Manager.setStaffID(null); // Clear the staff ID
                        choice = 0; // Exit the loop
                        break;
                    case 5:
                        if (staffID.startsWith("M")) {
                            HousekeeperMainMenu.clearScreen();
                            HotelManagerMain.main(null); // Return to Manager Menu
                        } else {
                            System.out.println("Access denied. Only managers can access this option.");
                        }
                        break;

                    case 0:
                        System.out.println("[Exiting system...]");
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number: " + e.getMessage());
                sc.nextLine();
                choice = 0;
            }
        } while (choice != 0);

    }
    private static int Menu_Cleaning() {
        int choice;
        System.out.println();

        do {
            System.out.println("\033c");
            System.out.println("===============================================");
            System.out.println("||                  Cleaning                 ||");
            System.out.println("===============================================");
            System.out.println("|| [1] Add Task                              ||");
            System.out.println("|| [2] View Task(s)                          ||");
            System.out.println("|| [3] History                               ||");
            System.out.println("|| [4] Return to Main Menu                   ||");
            System.out.println("|| [0] Exit                                  ||");
            System.out.println("===============================================");
            System.out.print("Enter an option: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    HousekeeperMainMenu.clearScreen();
                    CleaningTask.AddTask();
                    break;
                case 2:
                    HousekeeperMainMenu.clearScreen();
                    CleaningTask.ViewTasks();
                    break;
                case 3:
                    HousekeeperMainMenu.clearScreen();
                    CleaningTask.Report();
                    break;
                case 4:
                    HousekeeperMainMenu.clearScreen();
                    HousekeeperMainMenu.main(null);
                    break;
                case 0:
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 9);

        return choice;
    }

    private static int Menu_LostItem() {
        int choice;
        System.out.println();

        do {
            System.out.println("\033c");
            System.out.println("================================================");
            System.out.println("||                 Lost Item                  ||");
            System.out.println("================================================");
            System.out.println("|| [1] Add Item                               ||");
            System.out.println("|| [2] View Item(s)                           ||");
            System.out.println("|| [3] History                                ||");
            System.out.println("|| [4] Return to Main Menu                    ||");
            System.out.println("|| [0] Exit                                   ||");
            System.out.println("================================================");
            System.out.print("Enter an option: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    HousekeeperMainMenu.clearScreen();
                    LostItem.AddItem();
                    break;
                case 2:
                    HousekeeperMainMenu.clearScreen();
                    LostItem.ViewItems();
                    break;
                case 3:
                    HousekeeperMainMenu.clearScreen();
                    LostItem.Report();
                    break;
                case 4:
                    HousekeeperMainMenu.clearScreen();
                    HousekeeperMainMenu.main(null);
                    break;
                case 0:
                    System.out.println("[Exiting system...]");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
                    System.out.println();
            }
        } while (choice != 9);

        return choice;
    }

    private static int Menu_RoomServiceRequest() {
        int choice;
        System.out.println();

        do {
            System.out.println("\033c");
            System.out.println("================================================");
            System.out.println("||                Room Service                ||");
            System.out.println("================================================");
            System.out.println("|| [1] View Item(s)                           ||");
            System.out.println("|| [2] History                                ||");
            System.out.println("|| [3] Return to Main Menu                    ||");
            System.out.println("|| [0] Exit                                   ||");
            System.out.println("================================================");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    HousekeeperMainMenu.clearScreen();
                    RoomServiceRequest.ViewRequests();
                    break;
                case 2:
                    HousekeeperMainMenu.clearScreen();
                    RoomServiceRequest.Report();
                    break;
                case 3:
                    HousekeeperMainMenu.clearScreen();
                    HousekeeperMainMenu.main(null);
                    break;
                case 0:
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
                    System.out.println();
            }
        } while (choice != 9);

        return choice;
    }

    public static void clearScreen(){
        System.out.println("\033c");
    }

}