import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class CleaningTask {
    private static Scanner sc = new Scanner(System.in);
    private String taskId;
    private Room room;
    private Staff staff;
    private int status;

    private static Path filePathRoom = Paths.get("room.txt");
    private static Path filePathStaff = Paths.get("staff.txt");
    private static Path filePathCleaningTask = Paths.get("_CleaningTasks.txt");
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // Constructor
    public CleaningTask(String taskId, Room room, Staff staff, int status) {
        this.taskId = taskId;
        this.room = room;
        this.staff = staff;
        this.status = status;
    }

    // Getter
    public String getTaskId() {
        return taskId;
    }
    public Room getRoom() {
        return room;
    }
    public Staff getAssignedStaff() {
        return this.staff;
    }
    public int getStatus() {
        return this.status;
    }

    private String getTaskStatus() {
        try {
            if (this.getStatus() == 1)
                return "Completed";
            return "In Progress";
        } catch (Exception e) {
            return "In Progress";
        }
    }

    public Date getDate() {
        try {
            SimpleDateFormat sdf_ID = new SimpleDateFormat("yyyyMMddHHmmss");
            return sdf_ID.parse(this.getTaskId());
        } catch (Exception e) {
            e.printStackTrace();
            return new Date();
        }
    }

    // Setter task status
    public void setTaskStatus(int status) {
        this.status = status;

        this.updateTask();
    }

    private static String GenerateID() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return sdf.format(new Date());
    }

    // method to add cleaning task
    public static void AddTask() {
        try {
            ArrayList<Room> Rooms = LoadRoomsFromFile();
            ArrayList<Staff> Staffs = LoadStaffFromFile();
            ArrayList<CleaningTask> Tasks = LoadTasksFromFile();

            Room selectedRoom = null;
            Staff selectedStaff = null;

            // Room ID
            do {
                System.out.println();
                System.out.println("ROOM ID");

                for (int i = 0; i < Rooms.size(); i++) {
                    System.out.printf("%10s", Rooms.get(i).getId());

                    if ((i + 1) % 5 == 0) // Print a new line after every 5 rooms
                        System.out.println();
                }
                
                if (Rooms.size() % 5 != 0) {
                    System.out.println(); // Print a new line if the last row is incomplete
                }

                System.out.print("\nEnter room ID: ");
                String roomId = sc.nextLine().trim();
                if (roomId.equals("0"))
                    return;

                selectedRoom = findRoomById(roomId, Rooms);

                if (selectedRoom == null)
                    System.out.println("Invalid Room ID. Please enter again.");

                if (IsActiveTaskByRoomId(roomId, Tasks)) {
                    selectedRoom = null;
                    System.out.println("The room " + roomId + " is the cleaning process.");
                    System.out.println("\nEnter [1] to continue or [0] to return to HouseKeeper Menu: ");
                    String choice = sc.nextLine().trim();
                    if (choice.equals("0")) {
                        return;
                    } else if (choice.equals("1")) {
                        continue; // Continue to ask for room ID
                    } else {
                        System.out.println("Invalid choice. Please try again.");
                        continue; // Go back to ask again
                    }
                }

            } while (selectedRoom == null);

            // Staff
            do {
                System.out.println();
                System.out.println("Staff ID");

                int index = 1;
                for (Staff staff : Staffs) {
                    if (staff.getId().toUpperCase().startsWith("H")) {
                        System.out.printf("%20s", index + ". " + staff.getId() + "-" + staff.getName());
                        index++;

                        if (index % 4 == 1)
                        System.out.println();
                    }
                }

                if ((index - 1) % 5 != 0) {
                    System.out.println();
                }

                System.out.print("Enter Staff ID: ");
                String staffId = sc.nextLine().toUpperCase();

                // Verify
                if (!staffId.startsWith("H")) {
                    System.out.println("Invalid Staff ID. Please try again.");
                    continue;
                }

                selectedStaff = findHousekeeperId(staffId, Staffs);
                if (selectedStaff == null)
                    System.out.println("Invalid Staff ID. Please enter again.");

            } while (selectedStaff == null);

            // Status change to 0 - In Progress | 1 - Complete
            String ID = GenerateID();
            int Status = 0;

            CleaningTask Task = new CleaningTask(ID, selectedRoom, selectedStaff, Status);
            saveTaskToFile(Task);
            System.out.print("Cleaning task added successfully!");
            System.out.println("\nPress [ENTER] to continue...");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error: Add Clearning Task");
        }
    }

    // View Task
    public static void ViewTasks() {
        ArrayList<CleaningTask> Tasks = CleaningTask.LoadTasksFromFile();

        if (Tasks.isEmpty()) {
            System.out.println("No cleaning tasks found.");
            return;
        }

        int index = 1;
        System.out.println("\n=== Cleaning Tasks ===");
        for (int i = 0; i < Tasks.size(); i++) {
            CleaningTask task = Tasks.get(i);
            if (task.getStatus() == 1)
                continue;

            System.out.println("[" + (index++) + "]\n" + task);
        }

        System.out.print("\nSelect a task to manage (0 to go back): ");
        int taskIndex = sc.nextInt();
        sc.nextLine(); // Clear buffer

        if (taskIndex > 0 && taskIndex <= Tasks.size()) {
            ManageTask(Tasks.get(taskIndex - 1));
        }
    }

    private static void ManageTask(CleaningTask task) {
        System.out.println("\n=== Managing Task: " + task.getTaskId() + " ===");
        System.out.println(task);
        System.out.println("Options:");
        System.out.println("1. Mark as In Progress");
        System.out.println("2. Mark as Completed");
        System.out.println("3. Return to Menu");

        System.out.print("Enter choice: ");
        int choice = sc.nextInt();
        sc.nextLine(); // Clear buffer

        switch (choice) {
            case 1:
                task.setTaskStatus(0);// ("In Progress");
                System.out.println("Task marked as In Progress");
                System.out.println("\nPress [ENTER] to continue...");
                break;
            case 2:
                task.setTaskStatus(1);// ("Completed");
                System.out.println("Task marked as Completed");
                String update = null;
                do {
                    System.out.println();
                    System.out.println("Y - Available");
                    System.out.println("N - Occupied");
                    System.out.print("Update room status (Y/N): ");

                    update = sc.nextLine().toUpperCase();
                    System.out.println("\nPress [ENTER] to continue...");
                    sc.nextLine();
                } while (update == "Y" || update == "N");

                System.out.println("\nPress [ENTER] to continue...");
                task.updateRoomStatus(task.getRoom().getId(), update.charAt(0));
                break;
            default:
                return;
            
            
        }
    }

    public void cleanRoom() {
        System.out.println("Cleaning room" + room.getId() + "\nAssigned to: " + staff.getName());

        System.out.println("Dusting, vacumming, restocking, and sanutizing room");
        // status = "In Progress";

        updateTask();
    }

    public void updateRoomStatus(String roomID, char status) {
        String RoomStatus = "Occupied";
        if (status == 'Y')
            RoomStatus = "Available";

        List<String> content = new ArrayList<>();
        List<Room> Rooms = LoadRoomsFromFile();
        for (int i = 0; i < Rooms.size(); i++) {
            Room room = Rooms.get(i);

            if (room.getId().equals(roomID)) {
                room.setStatus(RoomStatus);
            }

            // REPLACE
            content.add(room.getId() + "|"
                    + room.getCapacity() + "|"
                    + room.getType() + "|"
                    + room.getDescription() + "|"
                    + String.format("%.2f",room.getPrice()) + "|"
                    + room.getStatus());
        }

        try {
            Files.write(filePathRoom, content);
            System.out.println("Room: " + roomID + "\nStatus updated to: " + RoomStatus);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public void updateTask() {
        ArrayList<CleaningTask> Tasks = LoadTasksFromFile();

        List<String> content = new ArrayList<>();

        for (int i = 0; i < Tasks.size(); i++) {
            CleaningTask task = Tasks.get(i);

            if (task.getTaskId().equals(this.taskId)) {
                task = this;
            }

            // REPLACE
            content.add(recordString(task));
        }

        try {
            Files.write(filePathCleaningTask, content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void saveTaskToFile(CleaningTask task) {
        if (!Files.exists(filePathCleaningTask)) {
            try {
                Files.createFile(filePathCleaningTask);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error createFile: " + filePathCleaningTask);
            }
        }

        try {
            String item = recordString(task) + System.lineSeparator();
        
            Files.write(filePathCleaningTask, item.getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error appending to file.");
            throw new RuntimeException("Error appending to file.");
        }
    }

    private static Room findRoomById(String roomId, ArrayList<Room> Rooms) {
        for (Room room : Rooms) {
            if (room.getId().equals(roomId)) {
                return room;
            }
        }

        return null;
    }

    private static Housekeeper findHousekeeperId(String staffId, ArrayList<Staff> Staffs) {
        for (Staff staff : Staffs) {
            if (staff.getId().equals(staffId)) {
                return new Housekeeper(staff.getId(), staff.getName());
            }
        }
        return null;
    }

    private static boolean IsActiveTaskByRoomId(String roomId, ArrayList<CleaningTask> Tasks) {
        for (CleaningTask tasks : Tasks) {
            if (tasks.getRoom().getId().equals(roomId))
                return true;
        }
        return false;
    }

    public static void Report() {
        ArrayList<CleaningTask> Tasks = LoadTasksFromFile();

        System.out.println();
        System.out.println("=== Cleaning ===");

        for (int i = 0, j = Tasks.size(); i < j; i++) {
            CleaningTask item = Tasks.get(i);
            System.out.println("[" + (i + 1) + "]\n" + item);
        }

        CustomerController.waitInput();
    }

    private static ArrayList<Room> LoadRoomsFromFile() {
        ArrayList<Room> rooms = new ArrayList<>();

        try {
            if (!Files.exists(filePathRoom))
                return rooms;

            List<String> lines = Files.readAllLines(filePathRoom);

            for (String line : lines) {
                String[] parts = line.split("\\|");

                String id = parts[0];
                int pax = Integer.parseInt(parts[1].trim());
                String roomType = parts[2];
                String description = parts[4];
                double price = Double.parseDouble(parts[3]);
                String status = parts[5].trim();
                Room room = new Room(id, roomType, price, pax, description, status);
                rooms.add(room);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return rooms;
    }

    private static ArrayList<Staff> LoadStaffFromFile() {
        ArrayList<Staff> staffs = new ArrayList<>();

        try {
            if (!Files.exists(filePathStaff))
                return staffs;

            List<String> lines = Files.readAllLines(filePathStaff);
            for (String line : lines) {
                String[] parts = line.split("\\|");

                String id = parts[0];
                String name = parts[1];
                String phoneNo = parts[2];
                char gender = parts[3].charAt(0);
                String icno = parts[4];
                double salary = Double.parseDouble(parts[5]);

                Staff staff = new Staff(id, name, phoneNo, gender, icno, salary);
                staffs.add(staff);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return staffs;
    }

    public static ArrayList<CleaningTask> LoadTasksFromFile() {
        ArrayList<Room> Rooms = LoadRoomsFromFile();
        ArrayList<Staff> Staffs = LoadStaffFromFile();

        ArrayList<CleaningTask> Tasks = new ArrayList<>();
        try {
            if (!Files.exists(filePathStaff))
                return Tasks;

            List<String> lines = Files.readAllLines(filePathCleaningTask);
            for (String line : lines) {
                String[] parts = line.split("\\|");

                String id = parts[0];
                Room room = findRoomById(parts[1], Rooms);
                Staff staff = findHousekeeperId(parts[2], Staffs);
                int status = Integer.parseInt(parts[3]);

                CleaningTask task = new CleaningTask(id, room, staff, status);
                Tasks.add(task);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return Tasks;
    }

    public static String recordString(CleaningTask task) {
        return task.getTaskId() + "|"
                + task.getRoom().getId() + "|"
                + task.getAssignedStaff().getId() + "|"
                + task.getStatus();
    }

    // toString
    public String toString() {
        try {

            return "Date: " + sdf.format(this.getDate()) +
                    "\nRoom: " + this.getRoom().getId() +
                    "\nAssigned to: " + this.getAssignedStaff().getName() +
                    "\nStatus: " + this.getTaskStatus() + "\n";
        } catch (Exception e) {
            return "";
        }
    }
}