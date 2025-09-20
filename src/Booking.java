import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

public class Booking {
    private String bookingId;
    private String customerId;
    private String roomType;
    private int nights;
    private double totalPrice;
    private String status;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String selectedRoomNumber; 

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd


    // Constructor
    public Booking(String bookingId, String customerId, String roomType, int nights, double totalPrice, String status, LocalDate checkInDate, LocalDate checkOutDate, String selectedRoomNumber) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.roomType = roomType;
        this.nights = nights;
        this.totalPrice = totalPrice;
        this.status = status;
        this.checkInDate = checkInDate; 
        this.checkOutDate = checkOutDate; 
        this.selectedRoomNumber = selectedRoomNumber;
    }




    // Constructor to initialize from a line in bookings.txt
    public Booking(String line) {
        String[] parts = line.split("\\|");
        if (parts.length != 9) {
            throw new IllegalArgumentException("Invalid booking data format: " + line);
        }

        try {
            this.bookingId = parts[0].trim();
            this.customerId = parts[1].trim();
            this.roomType = parts[2].trim();
            this.nights = Integer.parseInt(parts[3].trim());
            this.totalPrice = Double.parseDouble(parts[4].trim());
            this.status = parts[5].trim();
            this.checkInDate = LocalDate.parse(parts[6].trim(), DATE_FORMATTER);
            this.checkOutDate = LocalDate.parse(parts[7].trim(), DATE_FORMATTER);
            this.selectedRoomNumber = parts[8].trim();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Error parsing numeric fields in booking data: " + line, e);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Error parsing date fields in booking data: " + line, e);
        }
    }

    // Getters

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setcheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }   

    public void setcheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getNights() {
        return nights;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public String getSelectedRoomNumber() {
        return selectedRoomNumber;
    }

    public boolean overlapsWith(LocalDate periodStart, LocalDate periodEnd) {
        return !checkInDate.isAfter(periodEnd) && !checkOutDate.isBefore(periodStart.plusDays(1)); 
    }

    public int getNightsInPeriod(LocalDate periodStart, LocalDate periodEnd) {
        if (!overlapsWith(periodStart, periodEnd)) {
            return 0;//0 night for days of stay after the perioed end 
        }
        LocalDate actualStart = checkInDate.isBefore(periodStart) ? periodStart : checkOutDate;
        LocalDate actualEnd = checkOutDate.isAfter(periodEnd.plusDays(1)) ? periodEnd.plusDays(1) : checkOutDate;

        return (int) ChronoUnit.DAYS.between(actualStart, actualEnd);
    } 

    public boolean isActiveOnDate(LocalDate date) {
        return !checkInDate.isAfter(date) && checkOutDate.isAfter(date);
    }

    @Override
    public String toString() {
        return bookingId + "|"
               + customerId + "|" + roomType + "|" + nights + "|" + String.format("%.2f", totalPrice) + "|"
               + status + "|"
               + checkInDate.format(DATE_FORMATTER) + "|" // Format LocalDate to String
               + checkOutDate.format(DATE_FORMATTER) + "|" // Format LocalDate to String
               + selectedRoomNumber;
    }
}