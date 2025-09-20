public class Manager {
    private static String staffID;

    public static String getStaffID() {
        return staffID;
    }

    public static void setStaffID(String id) {
        staffID = id;
    }

    public static void clearSession() {
        staffID = null; 
    }
}
