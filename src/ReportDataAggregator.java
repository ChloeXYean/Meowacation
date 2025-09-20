import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ReportDataAggregator {

     private static final Logger LOGGER = Logger.getLogger(ReportDataAggregator.class.getName());

    public static class ReportSummary {
        double totalRevenue;
        double estimatedRoomRevenue;
        int totalAvailableRoomNights;
        int totalRoomNightsSold;
        int numberOfBookingsInPeriod;
        Map<String, Double> revenueByRoomType;
        int totalPhysicalRooms;
        long durationInNights;
    }

    public static ReportSummary calculateDataForPeriod(LocalDate startDate, LocalDate endDate,
            List<Booking> allBookings,
            List<Room> allRooms,
            List<Transaction> allTransactions) {

        if (startDate == null || endDate == null || allBookings == null || allRooms == null || allTransactions == null) {
            LOGGER.log(Level.SEVERE, "Cannot calculate report data due to null input parameters.");
            ReportSummary emptySummary = new ReportSummary();
            emptySummary.revenueByRoomType = new HashMap<>();
            return emptySummary;
        }
         if (endDate.isBefore(startDate)) {
             LOGGER.log(Level.SEVERE, "End date cannot be before start date for report calculation.");
             ReportSummary emptySummary = new ReportSummary();
             emptySummary.revenueByRoomType = new HashMap<>();
             return emptySummary;
         }


        ReportSummary summary = new ReportSummary();
        summary.revenueByRoomType = new HashMap<>();
        summary.durationInNights = ChronoUnit.DAYS.between(startDate, endDate.plusDays(1));

        summary.totalPhysicalRooms = allRooms.size();
        summary.totalAvailableRoomNights = (summary.durationInNights > 0)
                                           ? (int) (summary.totalPhysicalRooms * summary.durationInNights)
                                           : 0;

        int roomNightsSold = 0;
        int bookingCount = 0;
        double estimatedRoomRevenue = 0;

        for (Booking booking : allBookings) {
            if (booking != null && booking.overlapsWith(startDate, endDate)) {
                bookingCount++;
                int nights = booking.getNights();
                roomNightsSold += nights;

                if (nights > 0) {
                    try {
                        double totalPrice = booking.getTotalPrice();
                        double proratedRevenue = totalPrice - 200;
                         if (proratedRevenue < 0) {
                             LOGGER.log(Level.FINE, "Booking " + booking.getBookingId() + " resulted in potentially negative revenue after deposit deduction.");
                         }

                        estimatedRoomRevenue += proratedRevenue;
                        String roomType = booking.getRoomType();
                        if (roomType != null && !roomType.trim().isEmpty()) {
                             summary.revenueByRoomType.merge(roomType, proratedRevenue, Double::sum);
                        } else {
                             LOGGER.log(Level.WARNING, "Booking " + booking.getBookingId() + " has null or empty room type.");
                        }

                    } catch (Exception e) {
                         LOGGER.log(Level.WARNING, "Error processing booking ID " + (booking.getBookingId() != null ? booking.getBookingId() : "UNKNOWN"), e);
                    }
                }
            }
        }
        summary.totalRoomNightsSold = roomNightsSold;
        summary.numberOfBookingsInPeriod = bookingCount;
        summary.estimatedRoomRevenue = estimatedRoomRevenue;

        double revenueTotal = 0;
        for (Transaction transaction : allTransactions) {
            if (transaction == null) {
                 LOGGER.log(Level.WARNING, "Skipping null transaction object.");
                 continue;
            }

            java.util.Date legacyDate = transaction.getDate();
            if (legacyDate == null) {
                LOGGER.log(Level.WARNING, "Skipping transaction with null date: ID " + (transaction.getTransactionId() != null ? transaction.getTransactionId() : "UNKNOWN"));
                continue;
            }

            try {
                LocalDate transactionDate = legacyDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                if (!transactionDate.isBefore(startDate) && !transactionDate.isAfter(endDate)) {
                     revenueTotal += transaction.getTotalPrice();
                }
            } catch (Exception e) {
                 LOGGER.log(Level.WARNING, "Error processing transaction ID " + (transaction.getTransactionId() != null ? transaction.getTransactionId() : "UNKNOWN"), e);
            }
        }
        summary.totalRevenue = revenueTotal;

        LOGGER.log(Level.INFO, "Report data calculation complete for period " + startDate + " to " + endDate);
        return summary;
    }
}