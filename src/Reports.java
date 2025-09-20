import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Reports {
    public static void generateReports() {
        List<Room> hotelRooms = FileLoader.loadRooms();
        List<Booking> allBookings = FileLoader.loadBookings();
        List<Transaction> allTransactions = FileLoader.loadTransactions();
        RoomManagement.clear();
        System.out.println("\n=======================================================");
        System.out.println("||            HOTEL REPORT MANAGEMENT SYSTEM         ||");
        System.out.println("=======================================================");
        System.out.printf("|| Rooms          : %31d  ||", hotelRooms.size());
        System.out.printf("\n|| Bookings       : %31d  ||", allBookings.size());
        System.out.printf("\n|| Transactions   : %31d  ||", allTransactions.size());
        System.out.println("\n=======================================================");
    
        // --- Get Reporting Period from Manager ---
        Scanner scanner = new Scanner(System.in);
        LocalDate startDate = null, endDate = null;
        DateTimeFormatter inputFormatter = DateTimeFormatter.ISO_LOCAL_DATE; // YYYY-MM-DD
    
        while (startDate == null) {
            System.out.print("\nEnter report start date (YYYY-MM-DD): ");
            try {
                startDate = LocalDate.parse(scanner.nextLine(), inputFormatter);
            } catch (DateTimeParseException e) {
                System.out.println("\nInvalid date format. Please use YYYY-MM-DD.");
            }
        }
        while (endDate == null || endDate.isBefore(startDate)) {
            System.out.print("\nEnter report end date (YYYY-MM-DD): ");
            try {
                endDate = LocalDate.parse(scanner.nextLine(), inputFormatter);
                if (endDate.isBefore(startDate)) {
                    System.out.println("\nEnd date cannot be before start date.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("\nInvalid date format. Please use YYYY-MM-DD.");
            }
        }
    
        // --- Calculate Summary Data ---
        System.out.println("\nCalculating report data for " + startDate + " to " + endDate + "...");
        ReportDataAggregator.ReportSummary summary = ReportDataAggregator.calculateDataForPeriod(
                startDate, endDate, allBookings, hotelRooms, allTransactions);
        System.out.println("\nCalculation complete.");
    
        // --- Generate Reports using Updated Generator ---
        HotelReportGenerator reportGenerator = new HotelReportGenerator(summary, startDate, endDate);
    
        // --- Show Menu ---
        int choice = -1;
        while (choice != 0) {
            RoomManagement.clear();
            System.out.println("\n=================================================================");
            System.out.println("||                     GENERATE REPORT MENU                    ||");
            System.out.println("=================================================================");
            System.out.println("|| [1] Revenue Report                                          ||");
            System.out.println("|| [2] Occupancy Report                                        ||");
            System.out.println("|| [3] Performance Report                                      ||");
            System.out.println("|| [0] Return to Main Menu                                     ||");
            System.out.println("=================================================================");
            System.out.print("Please choose an option: ");
    
            try {
                choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1:
                        reportGenerator.generateRevenueReport();
                        break;
                    case 2:
                        reportGenerator.generateOccupancyReport();
                        break;
                    case 3:
                        reportGenerator.generatePerformanceReport();
                        break;
                    case 0:
                        System.out.println("\nReturning to the main menu...");
                        RoomManagement.clear();
                        return;
                    default:
                        System.out.println("\nInvalid choice. Please enter a number between 0 and 3.");
                        System.out.print("\nPress [ENTER] to return to the report menu...");
                        scanner.nextLine();
                }
            } catch (NumberFormatException e) {
                System.out.println("\nInvalid input. Please enter a valid number.");
                System.out.print("\nPress [ENTER] to return to the report menu...");
                scanner.nextLine();
            }
    
            if (choice > 0 && choice <= 3) {
                System.out.print("\nPress [ENTER] to return to the report menu...");
                scanner.nextLine(); // Pause
            }
        }
        System.out.println("\nReport generation finished.");
        System.out.print("\nPress [ENTER] to return to the report menu...");
        scanner.nextLine();
    }
}
