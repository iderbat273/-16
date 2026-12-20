# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

Кино театрын тасалбарын үнийн логик (TicketPricing) — спецификацитай,
гэхдээ хэрэгжүүлэлтэд ХЭД ХЭДЭН алдаа нуугдсан.

## Урсгал

1. **Тест дизайн** — `test-design.md`-д EP/BVA хүснэгт бөглөх
2. **Репо + CI** — branch protection, гурван хаалгатай `mvn -B verify`
3. **PR #1** — спецификациас тестүүд бичих → улаан → алдаа баримтжуулж засах → ногоон
4. **PR #2** — PIT mutation score хэмжиж сайжруулах
5. **Review** — `review-checklist.md`-ээр

## Командууд

```bash
mvn verify                                     # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html (test-compile-гүй бол «No mutations found»)
```

Дэлгэрэнгүйг лабораторийн удирдамжаас харна уу.

## PIT — mutation testing

Команд: `mvn -B test-compile org.pitest:pitest-maven:mutationCoverage` (mutators: `STRONGER`).

| Хэмжилт | Код / тестүүд | Generated | Killed | Score | Файл |
|---------|---------------|-----------|--------|-------|------|
| Эхлэл | starter (алдаатай код + 8 "аюулгүй" тест) | 31 | 23 | 74% | `results/pit-start.txt` |
| PR #2-ын өмнө | засварласан код + PR #1-ийн зааг тестүүд (28) | 32 | 32 | 100% | `results/pit-before.txt` |
| PR #2-ын дараа | ижил | 32 | 32 | 100% | `results/pit-after.txt` |

Засварын дараа мутантын тоо 31 → 32 болсон нь `price / 20`-г `price * 20 / 100` болгосноор PIT өөрчлөх арифметик оператор нэмэгдсэнтэй холбоотой.

**Яагаад PR #2-т амьд мутант үлдсэнгүй вэ?** Starter дээр амьд үлдсэн 8 мутант бүгд "заагийг нэгээр шилжүүлэх" эсвэл "нөхцөлийг үргэлж үнэн/худал болгох" төрлийнх байсан. Эхний 8 тест ангиудын ДУНДААС (3, 12, 30, 70 нас) утга авдаг тул ийм өөрчлөлтийг ялгаж чаддаггүй. PR #1-ийн BVA тестүүд яг тэдгээр заагийн хоёр талыг шалгадаг тул бүх мутант алагдсан. Иймээс нэмэлт тест бичих амьд мутант үлдээгүй — даалгаврын "PR #1-ийн зааг тестүүд сайн бол 100% гарч болно" гэсэн тохиолдол.

Starter-ийн амьд мутантууд ба тэднийг алсан PR #1-ийн тест:

| Мөр | Мутант (PIT) | Алсан тест (`test-design.md` ID) |
|-----|--------------|----------------------------------|
| 33 | `age < 0` → `age <= 0` (changed conditional boundary) | `basePriceAtBoundaries`: `basePrice(0) == 0` (T2) |
| 33 | `age > 120` → `age >= 120` (changed conditional boundary) | `basePriceAtBoundaries`: `basePrice(120) == 4000` (T9) |
| 33 | `age > 120` шалгалтыг `false` болгох (removed conditional) | `basePriceOutOfRangeThrows`: `basePrice(121)` (T10) |
| 36 | багачуудын зааг `<=` → `<` (changed conditional boundary) | `basePriceAtBoundaries`: `basePrice(5) == 0`, `basePrice(6) == 5000` (T3, T4) |
| 39 | `age <= 17` → `age < 17` (changed conditional boundary) | `basePriceAtBoundaries`: `basePrice(17) == 5000` (T5) |
| 42 | ахмадын зааг `>` ↔ `>=` (changed conditional boundary) | `basePriceAtBoundaries`: `basePrice(65) == 4000` (T8) |
| 55 | амралтын нэмэгдлийн `/` → `*` (Replaced integer division with multiplication) | `finalPriceMatchesSpec`: `finalPrice(30, true, 1) == 12000` (T15) — эхлэлийн `weekendCostsMore` зөвхөн "их эсэх"-ийг шалгадаг сул assert байсан |
| 57 | `groupSize >= 10`-ийг `true` болгох (removed conditional) | `finalPriceMatchesSpec`: `finalPrice(30, false, 1)`, `finalPrice(30, false, 9) == 10000` (T12, T13) |
