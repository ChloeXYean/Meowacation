import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class RoomService {
    private int roomNumber;
    private String requestType;
    private int requestAmount;
    private LocalDateTime requestTime;
    private String requestStatus;
    private Scanner sc = new Scanner(System.in);

    // Constructor
    public RoomService() {
        roomNumber = 0;
        requestType = "";
        requestAmount = 0;
        requestStatus = "";
    }

    // Getters
    public int getRoomNumber() {
        return roomNumber;
    }

    public int getRequestAmount() {
        return requestAmount;
    }

    public String getRequestType() {
        return requestType;
    }

    public String getRequestStatus() {
        return requestStatus;
    }

    // Setters
    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }

    public void setRequestAmount(int requestAmount) {
        this.requestAmount = requestAmount;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public void setRequestStatus(String requestStatus) {
        this.requestStatus = requestStatus;
    }

    // Methods
    public void promptRequest() {
        System.out.println("====================================");
        System.out.println("||          ROOM SERVICE          ||");
        System.out.println("====================================");

        System.out.print("Enter customer room number: ");
        roomNumber = sc.nextInt();
        sc.nextLine(); // Consume newline left-over

        System.out.print("Enter request: ");
        requestType = sc.nextLine();

        System.out.print("Enter request amount: ");
        requestAmount = sc.nextInt();
        sc.nextLine(); // Consume newline left-over

        requestTime = LocalDateTime.now();

        // Format the request time
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String formattedTime = requestTime.format(formatter);

        System.out.println("Request recorded at: " + formattedTime);
    }

    public void writeRequestToFile() {
        try (FileWriter writer = new FileWriter("RoomServiceRequests.txt", true)) { // Use try-with-resources for FileWriter
            requestStatus = "Pending";

            // Format the request time
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String formattedTime = requestTime.format(formatter);

            writer.write(roomNumber + "|" + requestType + "|" + requestAmount + "|" + formattedTime + "|" + requestStatus);
            writer.write("\n");
            System.out.println("Request successfully saved to file.");
        } catch (IOException e) {
            System.out.println("An error occurred while writing to the file.");
            e.printStackTrace();
        }
    }

    public void displayRoomService() {
        boolean continueLooping = true;

        while (continueLooping) {
            promptRequest(); // Updates instance variables
            writeRequestToFile(); // Uses updated instance variables

            System.out.print("\n[1] Return to Main Menu\n[0] Exit: ");
            int continueAnswer = sc.nextInt();
            sc.nextLine(); // Consume leftover newline

            if (continueAnswer == 1) {
                ReceiptionistMainMenu.clearScreen();
                System.out.println("\n[Returning to Main Menu...]\n");
                ReceiptionistMainMenu.main(null);
                continueLooping = false;
            } else if (continueAnswer == 0) {
                System.out.println("Exiting the system. Thank you!");
                System.exit(0);
            } else {
                System.out.println("Invalid input. Please enter 1 to RETURN TO MAIN MENU or 0 to EXIT.");
            }
        }
    }
}