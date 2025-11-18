import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LibraryUtils {
    public static class FineResult {
        public final long totalDays;
        public final long overdueDays;
        public final double totalFine;
        public FineResult(long totalDays, long overdueDays, double totalFine) {
            this.totalDays = totalDays;
            this.overdueDays = overdueDays;
            this.totalFine = totalFine;
        }
        @Override
        public String toString() {
            return "totalDays="+totalDays+", overdueDays="+overdueDays+", totalFine="+totalFine;
        }
    }

    /**
     * Calculate days and fine.
     * @param issueDate inclusive
     * @param returnDate inclusive/exclusive: will use DAYS.between(issue, return)
     * @param graceDays number of days without fine (e.g., 7)
     * @param finePerDay rate per overdue day
     */
    public static FineResult calculateFine(LocalDate issueDate, LocalDate returnDate, long graceDays, double finePerDay) {
        long totalDays = ChronoUnit.DAYS.between(issueDate, returnDate);
        long overdue = Math.max(0, totalDays - graceDays);
        double fine = overdue * finePerDay;
        return new FineResult(totalDays, overdue, fine);
    }
}
