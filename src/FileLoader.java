import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileLoader {

    private static final Logger LOGGER = Logger.getLogger(FileLoader.class.getName());
    private static final String ROOM_FILE = "room.txt";
    private static final String BOOKING_FILE = "Bookings.txt";
    private static final String TRANSACTION_FILE = "transactions.txt";
    private static final String DELIMITER = "\\|";

    public static List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File roomFile = new File(ROOM_FILE);

        if (!roomFile.exists()) {
            LOGGER.log(Level.SEVERE, "Error loading rooms: File not found at " + ROOM_FILE);
            return rooms;
        }

        try (Scanner readRoom = new Scanner(roomFile)) {
            int lineNumber = 0;
            while (readRoom.hasNextLine()) {
                lineNumber++;
                String line = readRoom.nextLine();
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER);
                if (parts.length == 6) {
                    try {
                        String id = parts[0].trim();
                        if (id.isEmpty()) {
                             LOGGER.log(Level.WARNING, "Skipping room line " + lineNumber + " due to empty room ID: " + line);
                             continue;
                        }
                        String floor = (id.length() > 0) ? id.substring(0, 1) : "?";
                        int capacity = Integer.parseInt(parts[1].trim());
                        String type = parts[2].trim();
                        double price = Double.parseDouble(parts[3].trim());
                        String description = parts[4].trim();
                        String status = parts[5].trim();

                        rooms.add(new Room(id, floor, capacity, type, description, price, status));
                    } catch (NumberFormatException e) {
                        LOGGER.log(Level.WARNING, "Skipping room line " + lineNumber + " due to number format error: " + line, e);
                    } catch (ArrayIndexOutOfBoundsException e) {
                         LOGGER.log(Level.WARNING, "Skipping room line " + lineNumber + " due to unexpected data structure: " + line, e);
                    } catch (Exception e) {
                         LOGGER.log(Level.WARNING, "Skipping room line " + lineNumber + " due to unexpected error: " + line, e);
                    }
                } else {
                    LOGGER.log(Level.WARNING, "Skipping room line " + lineNumber + " due to incorrect format (expected 6 parts, found " + parts.length + "): " + line);
                }
            }
        } catch (FileNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Error loading rooms file: File disappeared unexpectedly " + ROOM_FILE, e);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error reading rooms file: " + ROOM_FILE, e);
        }
        LOGGER.log(Level.INFO, "Loaded " + rooms.size() + " rooms from " + ROOM_FILE);
        return rooms;
    }

    public static List<Booking> loadBookings() {
        List<Booking> bookings = new ArrayList<>();
        File bookingFile = new File(BOOKING_FILE);

        if (!bookingFile.exists()) {
            LOGGER.log(Level.SEVERE, "Error loading bookings: File not found at " + BOOKING_FILE);
            return bookings;
        }

        try (Scanner readBookings = new Scanner(bookingFile)) {
             int lineNumber = 0;
            while (readBookings.hasNextLine()) {
                 lineNumber++;
                String line = readBookings.nextLine();
                if (line == null || line.trim().isEmpty() || line.startsWith("#")) {
                    continue;
                }
                try {
                    Booking booking = new Booking(line);
                    bookings.add(booking);
                } catch (IllegalArgumentException | DateTimeParseException | ArrayIndexOutOfBoundsException e) {
                    LOGGER.log(Level.WARNING, "Skipping booking line " + lineNumber + " due to parsing/validation error: " + line, e);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Skipping booking line " + lineNumber + " due to unexpected error: " + line, e);
                }
            }
        } catch (FileNotFoundException e) {
             LOGGER.log(Level.SEVERE, "Error loading bookings file: File disappeared unexpectedly " + BOOKING_FILE, e);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error reading bookings file: " + BOOKING_FILE, e);
        }
         LOGGER.log(Level.INFO, "Loaded " + bookings.size() + " bookings from " + BOOKING_FILE);
        return bookings;
    }

    public static List<Transaction> loadTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        File transactionFile = new File(TRANSACTION_FILE);
        SimpleDateFormat transactionDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);

         if (!transactionFile.exists()) {
            LOGGER.log(Level.SEVERE, "Error loading transactions: File not found at " + TRANSACTION_FILE);
            return transactions;
        }

        try (Scanner readTransactions = new Scanner(transactionFile)) {
             int lineNumber = 0;
            while (readTransactions.hasNextLine()) {
                 lineNumber++;
                String line = readTransactions.nextLine();
                if (line == null || line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER);
                if (parts.length == 6) {
                    try {
                        String transactionId = parts[0].trim();
                        String customerId = parts[1].trim();
                        String bookingId = parts[2].trim();
                        String paymentMethod = parts[3].trim();
                        String priceStr = parts[4].trim();
                        String dateStr = parts[5].trim();

                        if (transactionId.isEmpty() || customerId.isEmpty() || bookingId.isEmpty() || priceStr.isEmpty() || dateStr.isEmpty()) {
                             LOGGER.log(Level.WARNING, "Skipping transaction line " + lineNumber + " due to missing data: " + line);
                             continue;
                        }

                        double totalPrice = Double.parseDouble(priceStr);
                        Date date = transactionDateFormat.parse(dateStr);

                        transactions.add(new Transaction(transactionId, customerId, bookingId, paymentMethod, totalPrice, date));
                    } catch (NumberFormatException e) {
                        LOGGER.log(Level.WARNING, "Skipping transaction line " + lineNumber + " due to number format error: " + line, e);
                    } catch (ParseException e) {
                        LOGGER.log(Level.WARNING, "Skipping transaction line " + lineNumber + " due to date parse error: " + line, e);
                    } catch (ArrayIndexOutOfBoundsException e) {
                         LOGGER.log(Level.WARNING, "Skipping transaction line " + lineNumber + " due to unexpected data structure: " + line, e);
                    } catch (Exception e) {
                         LOGGER.log(Level.WARNING, "Skipping transaction line " + lineNumber + " due to unexpected error: " + line, e);
                    }
                } else {
                    LOGGER.log(Level.WARNING, "Skipping transaction line " + lineNumber + " due to incorrect format (expected 6 parts, found " + parts.length + "): " + line);
                }
            }
        } catch (FileNotFoundException e) {
             LOGGER.log(Level.SEVERE, "Error loading transactions file: File disappeared unexpectedly " + TRANSACTION_FILE, e);
        } catch (IOException e) {
             LOGGER.log(Level.SEVERE, "Error reading transactions file: " + TRANSACTION_FILE, e);
        }
         LOGGER.log(Level.INFO, "Loaded " + transactions.size() + " transactions from " + TRANSACTION_FILE);
        return transactions;
    }
}