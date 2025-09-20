import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class RoomServiceRequest {
    private String roomId;
    private String item;
    private int amount;
    private Date date;
    private String status;

    private static Path FilePath = Paths.get("RoomServiceRequests.txt");
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private static Scanner sc = new Scanner(System.in);

    public RoomServiceRequest(String roomId, String item, int amount, Date date, String status) {
        this.roomId = roomId;
        this.item = item;
        this.amount = amount;
        this.date = date;
        this.status = status;
    }

    public String getRoomId() {
        return this.roomId;
    }

    public String getItem() {
        return this.item;
    }

    public int getAmount() {
        return this.amount;
    }

    public Date getDate() {
        return this.date;
    }

    public String getStatus() {
        return this.status;
    }

    public String getDateString() {
        try {
            return sdf.format(this.getDate());
        } catch (Exception e) {

        }

        return "";
    }

    public void setStatus(String status) {
        this.status = status;

        this.updateRequest();
    }

    public static void ViewRequests() {
        ArrayList<RoomServiceRequest> Requests = LoadRoomServiceFromFile();
    
        if (Requests.isEmpty()) {
            System.out.println("No Room Service Request found.");
            return;
        }
    
        ArrayList<RoomServiceRequest> filteredRequests = new ArrayList<>();
        int index = 1;
    
        System.out.println("\n=== Room Service Request ===");
        for (RoomServiceRequest request : Requests) {
            if (request.getStatus().equals("Completed"))
                continue;
    
            filteredRequests.add(request);
            System.out.println("[" + (index++) + "]\n" + request);
        }
    
        if (filteredRequests.isEmpty()) {
            System.out.println("No pending requests found.");
            return;
        }
    
        System.out.print("\nSelect an item to manage (0 to go back): ");
        int itemIndex = sc.nextInt();
        sc.nextLine(); // Clear buffer
    
        if (itemIndex > 0 && itemIndex <= filteredRequests.size()) {
            ManageService(filteredRequests.get(itemIndex - 1));
        } else {
            System.out.println("Invalid selection. Please try again.");
        }
        System.out.println("\nPress [ENTER] to continue...");
    }

    private static void ManageService(RoomServiceRequest request) {
        System.out.println("\n=== Managing Room Service Request" + " ===");
        System.out.println(request);

        if (request.getStatus().equals("Pending")) {
            System.out.println("\nOptions:");
            System.out.println("[1] Mark as Completed");
            System.out.println("[2] Return to Menu");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // Clear buffer

            if (choice == 1) {
                request.setStatus("Completed");
                System.out.println("Item marked as returned");
            }
        } else {
            System.out.println("\nThis item has been 'Completed'. Press Enter to continue.");
            sc.nextLine();
        }
    }

    private void updateRequest() {
        ArrayList<RoomServiceRequest> RoomServiceRequests = LoadRoomServiceFromFile();

        List<String> content = new ArrayList<>();

        for (int i = 0; i < RoomServiceRequests.size(); i++) {
            RoomServiceRequest task = RoomServiceRequests.get(i);

            if (task.getDateString().equals(this.getDateString())) {
                task = this;
            }

            // REPLACE
            content.add(recordString(task));
        }

        try {
            Files.write(FilePath, content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static ArrayList<RoomServiceRequest> LoadRoomServiceFromFile() {
        ArrayList<RoomServiceRequest> RoomServices = new ArrayList<>();
    
        try {
            if (!Files.exists(FilePath)) {
                System.out.println("File not found: " + FilePath);
                return RoomServices;
            }
    
            List<String> lines = Files.readAllLines(FilePath);
            if (lines.isEmpty()) {
                System.out.println("File is empty: " + FilePath);
                return RoomServices;
            }
    
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"); // Adjust format as needed
    
            for (String line : lines) {
                String[] parts = line.split("\\|");
                if (parts.length != 5) {
                    System.out.println("Invalid line format: " + line);
                    continue;
                }
    
                try {
                    String roomId = parts[0];
                    String item = parts[1];
                    int amount = Integer.parseInt(parts[2]);
    
                    LocalDateTime ldt = LocalDateTime.parse(parts[3], formatter);
                    Date date = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    
                    String status = parts[4];
    
                    RoomServiceRequest request = new RoomServiceRequest(roomId, item, amount, date, status);
                    RoomServices.add(request);
                } catch (Exception e) {
                    System.out.println("Error parsing line: " + line);
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading room service requests from file: " + e.getMessage());
            e.printStackTrace();
        }
    
        return RoomServices;
    }
    public static void Report() {
        ArrayList<RoomServiceRequest> Requests = LoadRoomServiceFromFile();

        System.out.println();
        System.out.println("=== Room Service Request ===");

        for (int i = 0; i < Requests.size(); i++) {
            RoomServiceRequest request = Requests.get(i);
            System.out.println("[" + (i + 1) + "]\n" + request);
        }

        CustomerController.waitInput();
    }

    private static String recordString(RoomServiceRequest request) {
        String output = sdf.format(request.getDate());

        return request.getRoomId() + "|"
                + request.getItem() + "|"
                + request.getAmount() + "|"
                + output + "|"
                + request.getStatus();
    }

    // toString
    public String toString() {
        try {
            return "Date Request   : " + this.getDateString()
                    + "\nService Request: " + this.getItem() + " x" + this.getAmount()
                    + "\nStatus         : " + this.getStatus() + "\n";
        } catch (Exception e) {
            return "";
        }
    }
}