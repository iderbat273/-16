package mn.edu.must.sqat;

/**
 * Лаб 16 — Кино театрын тасалбарын үнийн логик.
 *
 * <p><b>СПЕЦИФИКАЦИ (үнэний эх сурвалж — тестээ ЭНЭНД тулгуурлаж бич!):</b></p>
 *
 * <p>basePrice(age) — насаар суурь үнэ:</p>
 * <ul>
 *   <li>age &lt; 0 эсвэл age &gt; 120 — IllegalArgumentException</li>
 *   <li>0-5 нас (багачууд) — 0 төгрөг (үнэгүй)</li>
 *   <li>6-17 нас (хүүхэд) — 5000 төгрөг</li>
 *   <li>18-64 нас (том хүн) — 10000 төгрөг</li>
 *   <li>65-120 нас (ахмад) — 4000 төгрөг</li>
 * </ul>
 *
 * <p>finalPrice(age, weekend, groupSize) — эцсийн үнэ:</p>
 * <ul>
 *   <li>groupSize &lt; 1 — IllegalArgumentException</li>
 *   <li>суурь үнийг basePrice-аар тооцно</li>
 *   <li>weekend үнэн бол суурь үнэ дээр 20% нэмэгдэл</li>
 *   <li>groupSize &gt;= 10 бол (нэмэгдлийн ДАРААХ үнээс) 15% хөнгөлөлт</li>
 *   <li>бүх тооцоо бүхэл тоогоор (int)</li>
 * </ul>
 *
 * <p>АНХААР: доорх хэрэгжүүлэлт спецификациас ХЭД ХЭДЭН газар зөрдөг.
 * Таны ажил — спецификациас тест бичиж зөрүүг илрүүлээд засах.</p>
 */
public final class TicketPricing {

    /** Насаар суурь үнэ тооцно. */
    public int basePrice(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("нас 0-120 хооронд байх ёстой");
        }
        if (age <= 5) {
            return 0;
        }
        if (age <= 17) {
            return 5000;
        }
        if (age >= 65) {
            return 4000;
        }
        return 10000;
    }

    /** Эцсийн үнэ: суурь + амралтын өдрийн нэмэгдэл + бүлгийн хөнгөлөлт. */
    public int finalPrice(int age, boolean weekend, int groupSize) {
        if (groupSize < 1) {
            throw new IllegalArgumentException("groupSize 1-ээс багагүй байх ёстой");
        }
        int price = basePrice(age);
        if (weekend) {
            price = price + price * 20 / 100;
        }
        if (groupSize >= 10) {
            price = price * 85 / 100;
        }
        return price;
    }
}
