import java.time.LocalDate;

public class CalculateTest {
    public static void main(String[] args) {
        // Case 1: return date before issue date (invalid)
        LocalDate issue = LocalDate.of(2025, 11, 10);
        LocalDate retBefore = LocalDate.of(2025, 11, 9);
        LibraryUtils.FineResult r1 = LibraryUtils.calculateFine(issue, retBefore, 7, 5.0);
        System.out.println("Case 1 (return before issue): " + r1);

        // Case 2: within grace period
        LocalDate retWithin = LocalDate.of(2025, 11, 15); // 5 days
        LibraryUtils.FineResult r2 = LibraryUtils.calculateFine(issue, retWithin, 7, 5.0);
        System.out.println("Case 2 (within grace): " + r2);

        // Case 3: overdue days
        LocalDate retOver = LocalDate.of(2025, 11, 25); // 15 days
        LibraryUtils.FineResult r3 = LibraryUtils.calculateFine(issue, retOver, 7, 5.0);
        System.out.println("Case 3 (overdue): " + r3);
    }
}
