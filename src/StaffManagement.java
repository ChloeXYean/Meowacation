import java.io.*;
import java.util.*;

public class StaffManagement {

    public static ArrayList<Staff> staffs = new ArrayList<>();

    public static void mainPage() {
        staffs = readStaffFile();
        Scanner sc = new Scanner(System.in);
        int action = -1;

        while (action != 0) {
            while (true) {
                System.out.println("\n=================================================================");
                System.out.println("||               HOTEL STAFF MANAGEMENT SYSTEM                 ||");
                System.out.println("=================================================================");
                System.out.println("|| [1] Add New Staff                                           ||");
                System.out.println("|| [2] Edit Staff                                              ||");
                System.out.println("|| [3] Delete Staff                                            ||");
                System.out.println("|| [4] Search Staff                                            ||");
                System.out.println("|| [0] Back                                                    ||");
                System.out.println("=================================================================");
                System.out.print("Please choose an action: ");

                if (sc.hasNextInt()) {
                    action = sc.nextInt();
                    sc.nextLine();

                    switch (action) {
                        case 1:
                            addNewStaff(staffs);
                            break;
                        case 2:
                            editStaff(staffs);
                            break;
                        case 3:
                            deleteStaff(staffs);
                            break;
                        case 4:
                            showStaff();
                            break;
                        case 0:
                            clear();
                            return;
                    }

                    if (action < 0 || action > 5) {
                        errorMessageNumber();
                        System.out.println("Press [ENTER] to continue..");
                        sc.nextLine();
                    }
                } else {
                    errorMessageNumber();
                    sc.next();
                    clear();
                }
            }
        }
    }

    public static void addNewStaff(ArrayList<Staff> currentStaffList) {
        clear();
        System.out.println("\n==================================================================");
        System.out.println("||                       ADD STAFF SYSTEM                       ||");
        System.out.println("==================================================================");
        Scanner sc = new Scanner(System.in);
        boolean detailsConfirm = false;

        String id, name, phoneNo, icNo, role = "";
        char gender;
        double salary = 0;
        System.out.println("\nStaff ID will auto generated.");
        System.out.println("\nPlease fill in the details below: ");
        System.out.print("==================================================================");

        do {
            while (true) {

                System.out.println("\nSelect Role:");
                System.out.println("[1] Normal Staff");
                System.out.println("[2] Housekeeper");
                System.out.println("[3] Receptionist");
                System.out.println("[4] Hotel Manager");
                System.out.print("Enter your choice (1-4): ");
                String roleChoice = sc.nextLine().trim();
                switch (roleChoice) {
                    case "1":
                        role = "Normal Staff";
                        break;
                    case "2":
                        role = "Housekeeper";
                        break;
                    case "3":
                        role = "Receptionist";
                        break;
                    case "4":
                        role = "Manager";
                        break;
                    default:
                        System.out.println("\nInvalid choice. Please select a valid role.");
                        continue;
                }
                break;
            }

            while (true) {
                System.out.print("\nStaff Name: ");
                name = sc.nextLine();
                if (name.isEmpty()) {
                    System.out.println("\nName cannot be empty. Please try again.");
                } else {
                    break;
                }
            }

            while (true) {
                System.out.print("\nPhone number (e.g. 0121234567): ");
                phoneNo = sc.nextLine().trim();
                if (phoneNo.length() == 10 && phoneNo.matches("\\d+")) {
                    break;
                } else {
                    System.out.println("\n[Invalid phone number format. Please enter exactly 10 digits]\n");
                }
            }

            while (true) {
                System.out.print("\nEnter IC Number: (E.g. 010131-12-1923): ");
                icNo = sc.nextLine();
                if (icNo.isEmpty()) {
                    System.out.println("\nIC Number cannot be blank. Please try agian.");
                } else {
                    if (icNo.length() <= 7) {
                        System.out.println("\nInvalid format. IC number is too short. Expected format: xxxxxx-xx-xxxx");
                    } else if (icNo.charAt(6) == '-' && icNo.charAt(9) == '-') {
                        break;
                    } else {
                        System.out.println("\nError. Invalid input. Please try again.");
                    }
                }
            }

            while (true) {
                System.out.print("\nEnter gender (M/F): ");
                String input = sc.nextLine().trim();
                if (input.isEmpty()) {
                    System.out.println("\nGender cannot be empty. Please try again.");
                } else {
                    if (input.length() != 1) {
                        System.out.println("\nInvalid format. Only one character is allowed for gender. Expected input: F (OR) M");
                    } else if (input.charAt(0) == 'F' || input.charAt(0) == 'f') {
                        gender = 'F';
                        break;
                    } else if (input.charAt(0) == 'M' || input.charAt(0) == 'm') {
                        gender = 'M';
                        break;
                    } else {
                        errorMessage();
                    }
                }
            }

            while (true) {
                System.out.print("\nEnter Salary: RM ");
                salary = sc.nextDouble();
                sc.nextLine();
                if (salary < 0 || salary == 0) {
                    System.out.println("\nSalary must be positive number.");
                } else {
                    break;
                }
            }
            Set<Integer> existingIds = new HashSet<>();
            int highestStaffNum = 0;
            String prefix = role.substring(0, 1).toUpperCase();

            for (Staff staff : currentStaffList) {
                if (staff.getId() != null && staff.getId().startsWith(prefix)) {
                    try {
                        String numberPart = staff.getId().substring(prefix.length());
                        int currentIdNum = Integer.parseInt(numberPart);
                        existingIds.add(currentIdNum);
                        if (currentIdNum > highestStaffNum) {
                            highestStaffNum = currentIdNum;
                        }
                    } catch (NumberFormatException | IndexOutOfBoundsException e) {
                        System.err.println("\nWarning: Skipping staff with unexpected ID format: " + staff.getId());
                    }
                }
            }

            int nextStaffId = -1;
            for (int i = 1; i <= highestStaffNum; i++) {
                if (!existingIds.contains(i)) {
                    nextStaffId = i;
                    break;
                }
            }

            if (nextStaffId == -1) {
                nextStaffId = highestStaffNum + 1;
            }
            id = prefix + String.format("%03d", nextStaffId);

            clear();
            System.out.println("\n==================================================================");
            System.out.println("||                  CONFIRM STAFF DETAILS BELOW                 ||");
            System.out.println("==================================================================");
            System.out.printf("|| %-15s: %-43s ||\n", "Role", role);
            System.out.printf("|| %-15s: %-43s ||\n", "Staff ID", id);
            System.out.printf("|| %-15s: %-43s ||\n", "Name", name);
            System.out.printf("|| %-15s: %-43s ||\n", "Gender", gender);
            System.out.printf("|| %-15s: %-43s ||\n", "Phone Number", phoneNo);
            System.out.printf("|| %-15s: %-43s ||\n", "IC Number", icNo);
            System.out.printf("|| %-15s: RM %-40.2f ||\n", "Salary", salary);
            System.out.println("==================================================================");

            while (true) {
                System.out.print("\nDo you confirm the details above are correct? (yes/no): ");
                String confirmation = sc.nextLine().trim().toLowerCase();

                if (confirmation.equalsIgnoreCase("yes")) {
                    detailsConfirm = true;
                    clear();
                    break;
                } else if (confirmation.equalsIgnoreCase("no")) {
                    System.out.print("\nDetails not confirmed. Please re-enter the staff information by pressing [ENTER] or press [Q] to exit: ");
                    String continueAdd = sc.nextLine().trim();
                    if (continueAdd.equalsIgnoreCase("q")) {
                        System.out.println("\nAdd new staff cancelled.");
                        clear();
                        return;
                    } else {
                        clear();
                        System.out.println("\n==============================================================");
                        System.out.println("|| RE-ENTER STAFF DETAILS                                   ||");
                        System.out.println("==============================================================");
                        System.out.println("\nPlease fill in the details below: ");
                        System.out.print("================================================================");
                        break;
                    }
                } else {
                    errorMessageWord();
                }
            }

        } while (!detailsConfirm);

        Staff staff = new Staff(role, id, name, phoneNo, gender, icNo, salary);
        staffs.add(staff);
        writeStaffFile(staffs, "staff.txt");
        System.out.println("\nStaff is added successfully!");
        System.out.println("\nPress [ENTER] to continue..");
        sc.nextLine();
    }

    public static void showStaff() {
        clear();
        Scanner sc = new Scanner(System.in);
        int search = 0;

        Map<Integer, String> choicesString = new HashMap<>();
        choicesString.put(1, "Staff ID");
        choicesString.put(2, "Staff Role");
        choicesString.put(3, "Staff Name");
        choicesString.put(4, "Staff Phone Number");
        choicesString.put(5, "Staff Gender");
        choicesString.put(6, "Staff IC Number");
        choicesString.put(7, "Staff Salary");

        while (true) {
            System.out.println("==================================================================");
            System.out.println("||                      SEARCH STAFF SYSTEM                    ||");
            System.out.println("==================================================================");
            System.out.println("|| [1] Staff ID                                                ||");
            System.out.println("|| [2] Staff Role                                              ||");
            System.out.println("|| [3] Staff Name                                              ||");
            System.out.println("|| [4] Staff Phone Number                                      ||");
            System.out.println("|| [5] Staff Gender                                            ||");
            System.out.println("|| [6] Staff IC Number                                         ||");
            System.out.println("|| [7] Staff Salary                                            ||");
            System.out.println("|| [0] Exit to Main Menu                                       ||");
            System.out.println("==================================================================");
            System.out.print("Please choose an option: ");

            if (sc.hasNextInt()) {
                search = sc.nextInt();
                sc.nextLine(); 

                if (search == 0) {
                    System.out.println("\nExiting to Main Menu...");
                    return;
                }

                if (search < 1 || search > 7) {
                    System.out.println("\nInvalid choice. Please select a valid option (1-7).");
                    System.out.println("\nPress [ENTER] to continue..");
                    sc.nextLine();
                    clear(); 
                    continue;
                }

                System.out.println("\nYou selected: " + choicesString.get(search));
                System.out.print("Enter the value to search: ");
                String searchValue = sc.nextLine().trim();

                if (searchValue.isEmpty()) {
                    System.out.println("\nError: Search value cannot be empty. Please try again.");
                    System.out.println("\nPress [ENTER] to continue..");
                    sc.nextLine();
                    clear(); 
                    continue;
                }

                Staff matchedStaff = searchStaffByAttributes(staffs, search, searchValue);

                if (matchedStaff != null) {
                    System.out.println("\nStaff Found:");
                    displayStaffDetails(matchedStaff);
                    System.out.println("\nPress [ENTER] to continue..");
                    sc.nextLine();
                } else {
                    System.out.println("\nNo staff found matching the given value.");
                }

                System.out.print("\nDo you want to search again? (yes/no): ");
                String searchAgain = sc.nextLine().trim().toLowerCase();
                if (!searchAgain.equals("yes")) {
                    System.out.println("\nExiting to Main Menu.");
                    System.out.println("\nPress [ENTER] to continue..");
                    sc.nextLine();
                    clear();
                    return;
                }
                clear(); 
            } else {
                System.out.println("\nInvalid input. Please enter a number between 0 and 7.");
                sc.next(); 
                System.out.println("\nPress [ENTER] to continue..");
                sc.nextLine();
                clear();
            }
        }
    }

    public static List<Staff> findAllStaffByGender(List<Staff> allStaff, String gender) {
        List<Staff> matches = new ArrayList<>();
        for (Staff staff : allStaff) {
            if (String.valueOf(staff.getGender()).equalsIgnoreCase(gender)) {
                matches.add(staff);
            }
        }
        return matches;
    }

    public static void editStaff(ArrayList<Staff> staffList) {
        clear();
        System.out.println("\n==================================================================");
        System.out.println("||                      EDIT STAFF SYSTEM                       ||");
        System.out.println("==================================================================");
        Scanner sc = new Scanner(System.in);
        boolean continueEditing = true;
    
        while (continueEditing) {
            System.out.print("\nEnter the Staff ID or Name to edit (or press 'q' to exit): ");
            String targetInput = sc.nextLine().trim();
    
            if (targetInput.equalsIgnoreCase("q")) {
                System.out.println("\nExiting the Edit Staff System...");
                return;
            }
    
            Staff staffToEdit = null;
            for (Staff staff : staffList) {
                if (staff.getId().equalsIgnoreCase(targetInput) || staff.getName().equalsIgnoreCase(targetInput)) {
                    staffToEdit = staff;
                    break;
                }
            }
    
            if (staffToEdit == null) {
                System.out.println("\n[ERROR: No staff found with the given ID or Name. Please try again.]");
                continue;
            }
    
            while (true) {
                clear(); 
                System.out.println("\n==================================================================");
                System.out.println("||                      EDIT STAFF SYSTEM                       ||");
                System.out.println("==================================================================");
                System.out.println("\nCurrent Details for Staff:");
                displayStaffDetails(staffToEdit); 
    
                System.out.println("\n=================================================================");
                System.out.println("||                  WHAT DO YOU WANT TO EDIT?                 ||");
                System.out.println("=================================================================");
                System.out.println("|| [1] Name                                                   ||");
                System.out.println("|| [2] Phone Number                                           ||");
                System.out.println("|| [3] Gender                                                 ||");
                System.out.println("|| [4] IC Number                                              ||");
                System.out.println("|| [5] Role                                                   ||");
                System.out.println("|| [6] Salary                                                 ||");
                System.out.println("|| [0] Exit                                                   ||");
                System.out.println("=================================================================");
                System.out.print("Please choose your option(s) [E.g. 1 // 1,2,3]: ");
                String editDetails = sc.nextLine().trim();
    
                if (!editDetails.matches("([1-6](,[1-6])*)|0")) {
                    System.out.println("\n[ERROR: Invalid input. Please enter numbers between 0 and 6, separated by commas if multiple.]");
                    continue;
                }
    
                String[] options = editDetails.split(",");
                boolean singleEdit = options.length == 1;
    
                for (String option : options) {
                    switch (option.trim()) {
                        case "1": // Edit Name
                            System.out.println("\n------------------ Edit Name ------------------");
                            System.out.print("\nEnter the new name: ");
                            String newName = sc.nextLine().trim();
                            if (newName.isEmpty()) {
                                System.out.println("\n[ERROR: Name cannot be empty. Please try again.]");
                            } else if (confirmAction(sc, "\nConfirm change name to '" + newName + "'?")) {
                                staffToEdit.setName(newName);
                                System.out.println("\nName updated successfully!");
                            } else {
                                System.out.println("\nName change cancelled.");
                            }
                            break;
    
                        case "2": // Edit Phone Number
                            System.out.println("\n------------------ Edit Phone Number ------------------");
                            System.out.print("\nEnter the new phone number: ");
                            String newPhone = sc.nextLine().trim();
                            if (newPhone.isEmpty() || !newPhone.matches("\\d{10}")) {
                                System.out.println("\n[ERROR: Invalid phone number. Please enter exactly 10 digits.]");
                            } else if (confirmAction(sc, "\nConfirm change phone number to '" + newPhone + "'?")) {
                                staffToEdit.setPhoneNo(newPhone);
                                System.out.println("\nPhone number updated successfully!");
                            } else {
                                System.out.println("\nPhone number change cancelled.");
                            }
                            break;
    
                        case "3": // Edit Gender
                            System.out.println("\n------------------ Edit Gender ------------------");
                            System.out.print("\nEnter the new gender (M/F): ");
                            String newGender = sc.nextLine().trim().toUpperCase();
                            if (!newGender.equals("M") && !newGender.equals("F")) {
                                System.out.println("\n[ERROR: Invalid gender. Please enter 'M' or 'F'.]");
                            } else if (confirmAction(sc, "\nConfirm change gender to '" + newGender + "'?")) {
                                staffToEdit.setGender(newGender.charAt(0));
                                System.out.println("\nGender updated successfully!");
                            } else {
                                System.out.println("\nGender change cancelled.");
                            }
                            break;
    
                        case "4": // Edit IC Number
                            System.out.println("\n------------------ Edit IC Number ------------------");
                            System.out.print("\nEnter the new IC number: ");
                            String newIc = sc.nextLine().trim();
                            if (newIc.isEmpty()) {
                                System.out.println("\n[ERROR: IC number cannot be empty. Please try again.]");
                            } else if (confirmAction(sc, "\nConfirm change IC number to '" + newIc + "'?")) {
                                staffToEdit.setIcNo(newIc);
                                System.out.println("\nIC number updated successfully!");
                            } else {
                                System.out.println("\nIC number change cancelled.");
                            }
                            break;
    
                        case "5": // Edit Role
                            System.out.println("\n------------------ Edit Role ------------------");
                            System.out.println("\nSelect New Role:");
                            System.out.println("[1] Normal Staff");
                            System.out.println("[2] Housekeeper");
                            System.out.println("[3] Receptionist");
                            System.out.println("[4] Hotel Manager");
                            System.out.print("Enter your choice (1-4): ");
                            String roleChoice = sc.nextLine().trim();
                            String newRole = "";
                            switch (roleChoice) {
                                case "1":
                                    newRole = "Normal Staff";
                                    break;
                                case "2":
                                    newRole = "Housekeeper";
                                    break;
                                case "3":
                                    newRole = "Receptionist";
                                    break;
                                case "4":
                                    newRole = "Manager";
                                    break;
                                default:
                                    System.out.println("\nInvalid choice. Please select a valid role.");
                                    continue;
                            }
    
                            // Generate new ID based on the new role
                            String prefix = newRole.substring(0, 1).toUpperCase();
                            int highestStaffNum = 0;
                            for (Staff staff : staffList) {
                                if (staff.getId().startsWith(prefix)) {
                                    try {
                                        int currentIdNum = Integer.parseInt(staff.getId().substring(1));
                                        if (currentIdNum > highestStaffNum) {
                                            highestStaffNum = currentIdNum;
                                        }
                                    } catch (NumberFormatException e) {
                                        System.err.println("\nWarning: Skipping staff with invalid ID format: " + staff.getId());
                                    }
                                }
                            }
                            String newId = prefix + String.format("%03d", highestStaffNum + 1);
    
                            if (confirmAction(sc, "\nConfirm change role to '" + newRole + "' with new ID '" + newId + "'?")) {
                                staffToEdit.setRole(newRole);
                                staffToEdit.setId(newId);
                                System.out.println("\nRole and ID updated successfully!");
                            } else {
                                System.out.println("\nRole change cancelled.");
                            }
                            break;
    
                        case "6": // Edit Salary
                            System.out.println("\n------------------ Edit Salary ------------------");
                            System.out.print("\nEnter the new salary (RM): ");
                            String newSalaryInput = sc.nextLine().trim();
                            try {
                                double newSalary = Double.parseDouble(newSalaryInput);
                                if (newSalary <= 0) {
                                    System.out.println("\n[ERROR: Salary must be a positive number. Please try again.]");
                                } else if (confirmAction(sc, "\nConfirm change salary to RM " + newSalary + "?")) {
                                    staffToEdit.setSalary(newSalary);
                                    System.out.println("\nSalary updated successfully!");
                                } else {
                                    System.out.println("\nSalary change cancelled.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("\n[ERROR: Invalid input. Please enter a valid number for the salary.]");
                            }
                            break;
    
                        case "0": // Exit
                            System.out.println("\nFinished editing Staff " + staffToEdit.getId() + ".");
                            clear();
                            continueEditing = false;
                            HotelManagerMain.main(null); // Return to Manager Menu
                            break;
    
                        default:
                            System.out.println("\nInvalid choice. Please enter a number between 1 and 6.");
                            break;
                    }
    
                    writeStaffFile(staffList, "staff.txt");
    
                    clear();
                    System.out.println("\n==================================================================");
                    System.out.println("||                      EDIT STAFF SYSTEM                       ||");
                    System.out.println("==================================================================");
                    System.out.println("\nCurrent Details for Staff " + staffToEdit.getId() + ":");
                    displayStaffDetails(staffToEdit);
    
                    if (singleEdit) {
                        System.out.println("\nEdit completed.");
                        System.out.println("\nPress [ENTER] to return to the main menu...");
                        sc.nextLine();
                        continueEditing = false;
                        clear();
                        break;
                    }
                }
            }
        }
    }
    public static void deleteStaff(ArrayList<Staff> currentStaffs) {
        clear();
        Scanner sc = new Scanner(System.in);
        System.out.println("\n==================================================================");
        System.out.println("||                      DELETE STAFF SYSTEM                     ||");
        System.out.println("==================================================================");
        String filename = "staff.txt";

        if (currentStaffs == null || currentStaffs.isEmpty()) {
            System.out.println("\nNo staff available to delete.");
            System.out.println("\nPress [ENTER] to return to the main menu...");
            sc.nextLine();
            return;
        }

        while (true) {
            System.out.print("\nPlease enter the staff ID that you want to delete (or type 'exit' to cancel): ");
            String idToDelete = sc.nextLine().trim();

            if (idToDelete.equalsIgnoreCase("exit")) {
                System.out.println("\nDelete staff operation cancelled.");
                clear();
                return;
            }

            Staff staffToDel = null;
            int staffIndex = -1;

            for (int i = 0; i < currentStaffs.size(); i++) {
                Staff currentStaff = currentStaffs.get(i);
                if (currentStaff != null && idToDelete.equalsIgnoreCase(currentStaff.getId())) {
                    staffToDel = currentStaff;
                    staffIndex = i;
                    break;
                }
            }

            if (staffToDel != null) {
                System.out.println("\nStaff Found:");
                displayStaffDetails(staffToDel);

                while (true) {
                    System.out.print("\nConfirm to delete this staff? (yes/no): ");
                    String deleteConfirm = sc.nextLine().trim();

                    if (deleteConfirm.equalsIgnoreCase("yes")) {
                        currentStaffs.remove(staffIndex);
                        System.out.println("\nStaff with ID '" + idToDelete + "' (" + staffToDel.getName() + ") has been deleted.");
                        writeStaffFile(currentStaffs, filename);
                        break;
                    } else if (deleteConfirm.equalsIgnoreCase("no")) {
                        System.out.println("\nDeletion cancelled for Staff ID '" + idToDelete + "' (" + staffToDel.getName() + ").");
                        break;
                    } else {
                        System.out.println("\nInvalid input. Please enter 'yes' or 'no'.");
                    }
                }
                break;
            } else {
                System.out.println("\nStaff with ID '" + idToDelete + "' not found. Please try again.");
            }
        }

        System.out.println("\nPress [ENTER] to continue...");
        sc.nextLine();
        clear();
    }

    public static Staff searchStaffByAttributes(ArrayList<Staff> staffs, int option, String value) {
        staffs = readStaffFile();
        Staff matchedStaff = null; // Initialize as null to indicate no match initially

        for (Staff staff : staffs) {
            boolean match = false;

            switch (option) {
                case 1:
                    match = staff.getId().equalsIgnoreCase(value);
                    break;
                case 2:
                    match = staff.getRole().equalsIgnoreCase(value);
                    break;
                case 3:
                    match = staff.getName().equalsIgnoreCase(value);
                    break;
                case 4:
                    match = staff.getPhoneNo().equalsIgnoreCase(value);
                    break;
                case 5:
                    char staffGender = staff.getGender();
                    char valueChar = value.charAt(0);
                    match = (Character.toUpperCase(staffGender) == Character.toUpperCase(valueChar));
                    break;
                case 6:
                    match = staff.getIcNo().equalsIgnoreCase(value);
                    break;
                case 7:
                    try {
                        double staffSalary = staff.getSalary();
                        match = (staffSalary == Double.parseDouble(value));
                    } catch (NumberFormatException e) {
                        System.out.println("\nInvalid salary format. Please enter a valid number.");
                        return null; // Exit early if the salary input is invalid
                    }
                    break;
            }

            if (match) {
                matchedStaff = staff; // Update matchedStaff if a match is found
                break; // Exit the loop once a match is found
            }
        }

        if (matchedStaff == null) {
            System.out.println("\nNo matching staff found.");
        }

        return matchedStaff;
    }

    public static void displayStaffDetails(Staff staff) {
        System.out.println("\n==================================================================");
        System.out.println("Staff Role: " + staff.getRole());
        System.out.println("Staff ID: " + staff.getId());
        System.out.println("Name: " + staff.getName());
        System.out.println("Phone Number: " + staff.getPhoneNo());
        System.out.println("Gender: " + staff.getGender());
        System.out.println("IC Number: " + staff.getIcNo());
        System.out.printf("Salary: RM %.2f ", staff.getSalary());
        System.out.println("\n==================================================================");
    }

    public static ArrayList<Staff> readStaffFile() {
        File staffFile = new File("staff.txt");
        if (!staffFile.exists()) {
            try {
                if (staffFile.createNewFile()) {
                    System.out.println("File created successfully. Please add staff details via 'Add Staff'");
                } else {
                    System.err.println("Failed to create file.");
                    return new ArrayList<>();
                }
            } catch (IOException ioEx) {
                System.err.println("Error: Couldn't create file 'staff.txt': " + ioEx.getMessage());
                return new ArrayList<>();
            }
        }

        ArrayList<Staff> staffs = new ArrayList<>();
        try (Scanner staffRead = new Scanner(staffFile)) {
            int lineNumber = 0;
            while (staffRead.hasNextLine()) {
                lineNumber++;
                String line = staffRead.nextLine();
                String[] parts = line.split("\\|");

                if (parts.length == 7) {
                    try {
                        String id = parts[0].trim();
                        String name = parts[1].trim();
                        String phoneNo = parts[2].trim();
                        String genderString = parts[3].trim();
                        char gender = genderString.isEmpty() ? 'U' : Character.toUpperCase(genderString.charAt(0));
                        String ic = parts[4].trim();
                        double salary = Double.parseDouble(parts[5].trim());
                        String role = parts[6].trim();
                        if (id.isEmpty()) {
                            System.err.println("Warning: Empty Staff ID on line " + lineNumber + ". Skipping line.");
                            continue;
                        }
                        char rolePrefix = id.charAt(0);
                        switch (rolePrefix) {
                            case 'H':
                                role = "Housekeeper";
                                break;
                            case 'R':
                                role = "Receptionist";
                                break;
                            case 'M':
                                role = "Manager";
                                break;
                            case 'N':
                                role = "Normal Staff";
                                break;
                            default:
                                role = "Unknown";
                                System.err.println("Warning: Unknown role prefix '" + rolePrefix + "' for Staff ID: " + id + " on line " + lineNumber);
                                break;
                        }
                        Staff readStaff = new Staff(role, id, name, phoneNo, gender, ic, salary);
                        staffs.add(readStaff);

                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing salary on line " + lineNumber + ": '" + parts[5].trim() + "'. Skipping line.");
                    } catch (Exception e) {
                        System.err.println("Error processing line " + lineNumber + ": " + e.getMessage() + ". Skipping line.");
                    }
                } else {
                    if (!line.trim().isEmpty()) {
                        System.err.println("Warning: Incorrect data format on line " + lineNumber + " (Expected 7 fields separated by '|'). Skipping line.");
                        System.err.println("   Line content: " + line);
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("File 'staff.txt' not found: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Error reading file 'staff.txt': " + e.getMessage());
        }
        return staffs;
    }

    public static void updateStaffFile(String staffId, int update, String newValue) {
        File staffFile = new File("staff.txt");

        if (!staffFile.exists()) {
            try {
                if (staffFile.createNewFile()) {
                    System.out.println("File not found, creating a new empty file.");
                    return;
                } else {
                    System.err.println("Failed to create file.");
                    return;
                }
            } catch (IOException e) {
                System.err.println("Error creating file: " + e.getMessage());
                return;
            }
        }

        List<String> updatedLines = new ArrayList<>();
        try (Scanner updateStaff = new Scanner(staffFile)) {
            while (updateStaff.hasNextLine()) {
                String line = updateStaff.nextLine();
                String[] parts = line.split("\\|");

                if (parts.length > 0 && staffId.equals(parts[0].trim())) {
                    switch (update) {
                        case 1: // Name
                            parts[1] = newValue;
                            break;
                        case 2: // Phone Number
                            parts[2] = newValue;
                            break;
                        case 3: // Gender
                            parts[3] = newValue;
                            break;
                        case 4: // IC Number
                            parts[4] = newValue;
                            break;
                        case 5: // Salary
                            parts[5] = newValue;
                            break;
                        case 6: // Role
                            parts[6] = newValue;
                            break;
                        default:
                            System.err.println("Warning: Invalid update code: " + update + " for staff ID: " + staffId);
                            break;
                    }
                }
                updatedLines.add(String.join("|", parts));
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return;
        }

        try (FileWriter writer = new FileWriter("staff.txt", false)) {
            for (String updatedLine : updatedLines) {
                writer.write(updatedLine + System.lineSeparator());
            }
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

    public static void writeStaffFile(ArrayList<Staff> staffs, String filename) {
        File staffFile = new File(filename);

        if (!staffFile.exists()) {
            try {
                if (staffFile.createNewFile()) {
                    System.out.println("File created successfully. Ready to store staff data.");
                } else {
                    System.err.println("Failed to create file: " + filename);
                    return;
                }
            } catch (IOException ioEx) {
                System.err.println("Error: Couldn't create file '" + filename + "': " + ioEx.getMessage());
                return;
            }
        }

        try (FileWriter fileWriter = new FileWriter(staffFile, false)) {
            for (Staff staff : staffs) {
                String prefix = "";
                switch (staff.getRole().toLowerCase()) {
                    case "housekeeper":
                        prefix = "H";
                        break;
                    case "receptionist":
                        prefix = "R";
                        break;
                    case "manager":
                        prefix = "M";
                        break;
                    case "normal staff":
                        prefix = "N";
                        break;
                    default:
                        prefix = "U";
                        break;
                }

                String numericPart = staff.getId().replaceAll("\\D", ""); // Remove non-numeric characters
                String newId = prefix + String.format("%03d", Integer.parseInt(numericPart));
                staff.setId(newId);

                String gender = String.valueOf(staff.getGender());
                String salary = String.valueOf(staff.getSalary());

                String line = String.join("|",
                        staff.getId(),
                        staff.getName(),
                        staff.getPhoneNo(),
                        gender,
                        staff.getIcNo(),
                        salary,
                        staff.getRole()
                );
                fileWriter.write(line + System.lineSeparator());
            }
        } catch (IOException e) {
            System.err.println("Error writing to file '" + filename + "': " + e.getMessage());
        }
    }

    private static boolean confirmAction(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (yes/no): ");
            String confirmation = scanner.nextLine().trim();
            if (confirmation.equalsIgnoreCase("yes")) {
                return true;
            }
            if (confirmation.equalsIgnoreCase("no")) {
                return false;
            }
            errorMessageWord();
        }

    }

    public static void errorMessage() {
        System.out.print("\n===================================\n");
        System.out.println("\nError. Invalid input. Please try again.");
    }

    public static void errorMessageNumber() {
        System.out.print("\n===================================\n");
        System.out.println("\nError. Invalid input. Please input the correct number.");
    }

    public static void errorMessageWord() {
        System.out.print("\n===================================\n");
        System.out.println("\nError. Invalid input. Please input the correct word.");
    }

    public static void errorMessageBlank() {
        System.out.print("\n===================================\n");
        System.out.println("\nError. Input cannot be empty. Please try again");
    }

    public static void clear() {
        System.out.println("\033[H\033[2J");
    }

}
