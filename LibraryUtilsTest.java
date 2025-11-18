import java.time.LocalDate;

public class LibraryUtilsTest {
    public static void main(String[] args) {
        LocalDate issue = LocalDate.of(2025,11,1);
        LocalDate ret = LocalDate.of(2025,11,15);
        LibraryUtils.FineResult r = LibraryUtils.calculateFine(issue, ret, 7, 5.00);
        System.out.println("Test issue="+issue+" return="+ret+" -> "+r);
    }
}
