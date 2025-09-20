import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class LostItem {
    private String lostItemId;
    private String description;
    private String placeFound;
    private char returned;

    private static Path FilePath = Paths.get("_LostItems.txt");
    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private static Scanner sc = new Scanner(System.in);

    public LostItem(String ID, String placeFound, char returned, String description) {
        this.lostItemId = ID;
        this.placeFound = placeFound;
        this.returned = returned;
        this.description = description;
    }

    // Accessor/getter
    public String getId() {
        return this.lostItemId;
    }

    public String getPlaceFound() {
        return this.placeFound;
    }

    public char getStatus() {
        return this.returned;
    }

    public String getDescription() {
        return this.description;
    }

    public Date getDate() {
        try {
            SimpleDateFormat sdf_ID = new SimpleDateFormat("yyyyMMddHHmmss");
            return sdf_ID.parse(this.lostItemId);
        } catch (Exception e) {
            e.printStackTrace();
            return new Date();
        }
    }

    public String IsReturned() {
        try {
            if (this.getStatus() == 'Y')
                return "Returned";
            return "Not Returned";
        } catch (Exception e) {
            return "Not Returned";
        }
    }

    // Mutator/setter
    public void setReturned(char returned) {
        this.returned = returned;

        this.updateLostItem();
    }

    // toString
    public String toString() {
        try {
            return "Date Found : " + sdf.format(this.getDate())
                    + "\nPlace Found: " + placeFound
                    + "\nDescription: " + description
                    + "\nStatus     : " + this.IsReturned() + "\n";
        } catch (Exception e) {
            return "";
        }
    }

    private static String GenerateID() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        return sdf.format(new Date());
    }

    public static LostItem AddItem() {
            System.out.println("===============================================");
            System.out.println("||               Add Lost Item               ||");
            System.out.println("===============================================");
        System.out.println();

        // Description
        System.out.print("Enter description: ");
        String description = sc.nextLine();

        // PlaceFound
        System.out.print("Enter place found: ");
        String placeFound = sc.nextLine();

        String ID = GenerateID();

        System.out.println("Item saved to file.");
        CustomerController.waitInput();

        LostItem lostItem = new LostItem(ID, placeFound, 'N', description);

        if (!Files.exists(FilePath)) {
            try {
                Files.createFile(FilePath);
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Error createFile: " + FilePath);
            }
        }

        try {
            String item = recordString(lostItem) + "\n";

            Files.write(FilePath, item.getBytes(), StandardOpenOption.APPEND);

            System.out.println("Lost item added successfully!");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error appending to file.");
        }
        System.out.println("\nPress [ENTER] to continue...");

        return lostItem;
    }

    public static void ViewItems() {
        ArrayList<LostItem> LostItems = LoadLostItemsFromFile();

        if (LostItems.isEmpty()) {
            System.out.println("No lost items found.");
            return;
        }

        int index = 1;
        System.out.println("\n=== Lost Items ===");
        for (int i = 0; i < LostItems.size(); i++) {
            LostItem item = LostItems.get(i);
            if (item.getStatus() == 'Y')
                continue;

            System.out.println("[" + (index++) + "]\n" + item);
        }

        System.out.print("\nSelect an item to manage (0 to go back): ");
        int itemIndex = sc.nextInt();
        sc.nextLine(); // Clear buffer

        if (itemIndex > 0 && itemIndex <= LostItems.size()) {
            LostItem item = null;

            int temp = 1;
            for (int i = 0; i < LostItems.size(); i++) {
                LostItem L = LostItems.get(i);
                if (L.getStatus() == 'Y')
                    continue;

                if (temp == itemIndex) {
                    item = L;
                    break;
                }
                temp++;
            }

            if (item != null){
                ManageItem(item);
            }
            else {
            System.out.println("Invalid selection. Please try again.");
            }
        }
    }

    private static void ManageItem(LostItem item) {
        System.out.println("\033c");
        System.out.println("\n=== Managing Lost Item: " + item.getId() + " ===");
        System.out.println(item);

        if (item.getStatus() == 'N') {
            System.out.println("\nOptions:");
            System.out.println("1. Mark as Returned");
            System.out.println("2. Return to Menu");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // Clear buffer

            if (choice == 1) {
                item.setReturned('Y');
                System.out.println("Item marked as returned");

                System.out.println("\nPress [ENTER] to continue...");
            }
        } else {
            System.out.println("\nThis item has been returned. Press Enter to continue.");
            sc.nextLine();
        }
    }

    public void updateLostItem() {
        ArrayList<LostItem> LostItems = LoadLostItemsFromFile();

        List<String> content = new ArrayList<>();

        for (int i = 0; i < LostItems.size(); i++) {
            LostItem task = LostItems.get(i);

            if (task.getId().equals(this.getId())) {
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

    public static void Report() {
        ArrayList<LostItem> LostItems = LoadLostItemsFromFile();

        System.out.println();
        System.out.println("=== Lost Item ===");

        for (int i = 0; i < LostItems.size(); i++) {
            LostItem item = LostItems.get(i);
            System.out.println("[" + (i + 1) + "]\n" + item);
        }

        System.out.println("\nPress [ENTER] to continue...");
        CustomerController.waitInput();
    }

    private static ArrayList<LostItem> LoadLostItemsFromFile() {
        ArrayList<LostItem> LostItems = new ArrayList<>();

        try {
            if (!Files.exists(FilePath))
                return LostItems;

            List<String> lines = Files.readAllLines(FilePath);
            for (String line : lines) {
                String[] parts = line.split("\\|");

                String id = parts[0];
                String place = parts[1];
                char returned = parts[2].charAt(0);

                String desc = parts[3];
                LostItem item = new LostItem(id, place, returned, desc);
                LostItems.add(item);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return LostItems;
    }

    private static String recordString(LostItem lostItem) {
        return lostItem.getId() + "|"
                + lostItem.getPlaceFound() + "|"
                + lostItem.getStatus() + "|"
                + lostItem.getDescription();
    }
}