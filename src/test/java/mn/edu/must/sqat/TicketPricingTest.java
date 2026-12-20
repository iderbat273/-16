package mn.edu.must.sqat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ЭХЛЭЛИЙН тестүүд — ангиудын ДУНДААС авсан "аюулгүй" утгууд.
 *
 * <p>Эдгээр бүгд ногоон. Гэхдээ Лаб 9, 11-ийн сургамжийг сана:
 * хамралт өндөр, тест ногоон байлаа гээд код зөв гэсэн үг БИШ.
 * Таны ажил: спецификациас ЗААГ утгын тестүүд нэмж зөрүүг илрүүлэх.</p>
 */
class TicketPricingTest {

    private final TicketPricing tp = new TicketPricing();

    @Test
    @DisplayName("basePrice: багачууд (3 нас) үнэгүй")
    void toddlerFree() {
        assertEquals(0, tp.basePrice(3));
    }

    @Test
    @DisplayName("basePrice: хүүхэд (12 нас) 5000")
    void childPrice() {
        assertEquals(5000, tp.basePrice(12));
    }

    @Test
    @DisplayName("basePrice: том хүн (30 нас) 10000")
    void adultPrice() {
        assertEquals(10000, tp.basePrice(30));
    }

    @Test
    @DisplayName("basePrice: ахмад (70 нас) 4000")
    void seniorPrice() {
        assertEquals(4000, tp.basePrice(70));
    }

    @Test
    @DisplayName("basePrice: сөрөг нас exception")
    void negativeAgeThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.basePrice(-1));
    }

    @Test
    @DisplayName("finalPrice: groupSize 0 exception")
    void zeroGroupThrows() {
        assertThrows(IllegalArgumentException.class, () -> tp.finalPrice(30, false, 0));
    }

    @Test
    @DisplayName("finalPrice: амралтын өдөр үнэ нэмэгддэг (СУЛ тест!)")
    void weekendCostsMore() {
        // Лаб 11-ийн 'сул assert'-ын жишээ: чиглэлийг л шалгаж байна, ХЭМЖЭЭГ биш.
        // Спецификаци яг хэд гэж хэлж байгааг тестээр шалгах нь ТАНЫ даалгавар.
        assertTrue(tp.finalPrice(30, true, 1) > tp.finalPrice(30, false, 1));
    }

    @Test
    @DisplayName("finalPrice: 10 хүний бүлэг, энгийн өдөр 8500")
    void groupDiscountWeekday() {
        assertEquals(8500, tp.finalPrice(30, false, 10));
    }
}
