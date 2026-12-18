package api;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static api.StoreService.*;

// Błędne dane powinny zostać odrzucone przed otwarciem transakcji.
class StoreServiceTest {
    private final StoreService service = new StoreService(null);

    @Test
    void rejectsNegativePrice() {
        var request = new NewLaptop(1L, "X1", "Lenovo", model.LaptopCondition.Sprawny,
                2024, -1.0, "ABC", "i5", "Iris", 16);
        assertEquals(400, assertThrows(Problem.class, () -> service.addLaptop(request)).status);
    }

    @Test
    void rejectsInvalidRating() {
        for (int score : new int[]{-1, 6}) {
            var request = new NewRating(1L, score, "");
            assertEquals(400, assertThrows(Problem.class, () -> service.addRating(request)).status);
        }
    }

    @Test
    void rejectsEmptyName() {
        var request = new NewBranch("  ", 2);
        assertEquals(400, assertThrows(Problem.class, () -> service.addBranch(request)).status);
    }
}
