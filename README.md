# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

- **Овог нэр:** Б.Идэрбат
- **Оюутны код:** B242270075
- **GitHub:** [iderbat273](https://github.com/iderbat273)
- **Хэлбэр:** ганцаарчилсан (review — self-review)

`results/versions.txt`:

```
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
Maven home: /opt/maven
Java version: 21.0.13.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.18.44-fc-v3140", arch: "amd64", family: "unix"
```

> Локал машин JDK 21 дээр `maven.compiler.release=17`-оор хөрвүүлсэн; CI нь Temurin JDK 17 ашигладаг.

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

---

# Тайлан

## Хэсэг 1: Тест дизайн

Бөглөсөн хүснэгт: [`test-design.md`](test-design.md) — basePrice-ийн 6 EP анги (E1–E6), finalPrice-ийн weekend/groupSize ангиуд (F1–F5), 8 зааг (−1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1 ба 9/10, weekend false/true), 20 тесттэй төлөвлөгөө (T1–T20). Хүлээгдэх утгыг зөвхөн Javadoc спецификациас тооцсон.

Дизайн тестээс ӨМНӨ байсны нотолгоо — PR #1-ийн commit-уудын дараалал (`feature/spec-tests` салбар, `git log`):

```
79b0751 docs: test design (EP + BVA) from spec before tests
6bed42e test: spec-based EP/BVA tests (red: 6 failures expose bugs)
4bef4f3 fix: bug #1 — age 6 is a child (5000), toddler range is 0-5
21f521b fix: bug #2 — age 65 is a senior (4000)
90d5bfd fix: bug #3 — weekend surcharge is 20%, not 5%
2ed9d7b docs: add mvn-verify-fixed.txt (all 28 tests green)
```

## Хэсэг 2: Репо + хамгаалагдсан `main`

Ruleset `protect-main` (Settings → Rules → Rulesets), Enforcement: **Active**, Target: default branch (`main`), Bypass list: **хоосон**:

| Дүрэм | Тохиргоо |
|-------|----------|
| Restrict deletions | идэвхтэй |
| Block force pushes | идэвхтэй |
| Require a pull request before merging | Required approvals: **0** (ганцаарчилсан ажил) |
| Require status checks to pass | **`build`**, Require branches to be up to date: идэвхтэй |

`main` руу шууд push хийхэд татгалзсан (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

## Хэсэг 3: PR #1 — тестүүд алдааг илчилнэ

PR #1: https://github.com/iderbat273/-16/pull/1

Starter: 8 тест ногоон, мөрийн хамралт 100% (`results/jacoco-start.csv`: `LINE_MISSED = 0`, `LINE_COVERED = 18`) — гэхдээ код алдаатай.

`test-design.md`-ийн төлөвлөгөөг `@ParameterizedTest` + `@CsvSource`-оор JUnit тест болгоход (эхний 8 тестийг регресс болгон хадгалсан) `results/mvn-test-red.txt`: **`Tests run: 28, Failures: 6`**. 6 унасан тест нь кодын **3 өөр байрлал**-ын алдаанаас үүдэлтэй:

| Алдаа № | Мөр/код (starter) | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл |
|---------|-------------------|----------------------|---------------------------------------------|-------|
| 1 | `TicketPricing.java:36` — `if (age <= 6) { return 0; }` | 0-5 нас — 0, 6-17 нас — 5000 | `basePriceAtBoundaries[3]` (`basePrice(6)`, T4): `expected: <5000> but was: <0>` | Зааг (off-by-one, 5/6) |
| 2 | `TicketPricing.java:42` — `if (age > 65) { return 4000; }` | 65-120 нас (ахмад) — 4000 | `basePriceAtBoundaries[7]` (`basePrice(65)`, T8): `expected: <4000> but was: <10000>` | Зааг (`>` ба `>=` андуурсан, 64/65) |
| 3 | `TicketPricing.java:55` — `price = price + price / 20;` | weekend үнэн бол суурь үнэ дээр **20%** нэмэгдэл (`/ 20` нь 5%) | `finalPriceMatchesSpec[4]` (`finalPrice(30, true, 1)`, T15): `expected: <12000> but was: <10500>`; мөн `[5]` `expected: <10200> but was: <8925>`, `[6]` `expected: <6000> but was: <5250>`, `[7]` `expected: <4080> but was: <3570>` | Тогтмол (буруу хувь) |

Засвар — алдаа бүрд зөвхөн `src/main/java/.../TicketPricing.java`-гийн нэг мөрийг өөрчилсөн тусдаа commit:

| Алдаа | Засвар | Commit | CI `build` |
|-------|--------|--------|-----------|
| — | спецификациас тестүүд | `6bed42e` | ❌ failure (6 тест) |
| 1 | `age <= 6` → `age <= 5` | `4bef4f3` | ❌ failure (үлдсэн 5 тест) |
| 2 | `age > 65` → `age >= 65` | `21f521b` | ❌ failure (үлдсэн 4 тест) |
| 3 | `price / 20` → `price * 20 / 100` | `90d5bfd` | ✅ success |

Засварын дараа `results/mvn-verify-fixed.txt`: `You have 0 Checkstyle violations.`, `Tests run: 28, Failures: 0, Errors: 0, Skipped: 0`, `All coverage checks have been met.`, `BUILD SUCCESS`.

### Self-review (PR #1-ийн inline сэтгэгдэл)

| Олдвор | Checklist-ийн чиглэл | Хариу |
|--------|----------------------|-------|
| `TicketPricing.java:40` — үнэ, насны заагууд "magic number" | 3. Уншигдах байдал | Зөвшөөрсөн, гэхдээ тусдаа refactor-д үлдээв — засварын commit-ууд зөвхөн алдаатай мөрийг өөрчлөх ёстой |
| `TicketPricing.java:55` — `* 20 / 100`, `* 85 / 100` бүхэл хуваалтаар таслагдах уу? | 1. Зөв байдал | Шалгасан, асуудалгүй — бүх суурь үнэ 100-ийн үржвэр; T16, T18 (10200, 4080) баталсан |
| `TicketPricingTest.java:117` — `groupSize = -1`-ийг тестлэх үү? | 2. Тестүүд | Няцаасан — F1 ангийн эквивалент утга; BVA-д 0/1 зааг хангалттай |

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

## Дүгнэлт

BVA техник гурван алдааны гурвыг нь барив: 5/6 ба 64/65-ын заагийн тестүүд хоёр off-by-one алдааг, weekend-ийн яг тоог шалгасан EP тестүүд 20%-ийн оронд 5% нэмдэг тогтмолын алдааг илрүүлсэн. Starter-ийн 8 "ногоон" тест юу ч олоогүй шалтгаан нь тэд ангиудын дунджаас (3, 12, 30, 70 нас) утга авдаг, заагийг огт шалгадаггүй, мөн `weekendCostsMore` нь зөвхөн "их эсэх"-ийг шалгадаг сул assert байсанд оршино. Тэр 8 тест мөрийн хамралтыг 100% болгосон ч mutation score нь 74% (31-ээс 23) байсан нь хамралт "код ажилласан эсэх"-ийг, mutation score "тест буруу кодыг ялгаж чадах эсэх"-ийг хэмждэг гэдгийг харуулав. Starter дээр амьд үлдсэн 8 мутантын 3 нь (36, 42, 55-р мөр) яг алдаа нуугдсан мөрүүд дээр байсан тул PIT нь тестийн сохор цэг хаана байгааг, тэр нь алдаа хаана нуугдаж болохыг урьдчилан зааж өгсөн. Тестийг спецификациас, кодоос өмнө бичсэн нь чухал байсан: кодыг "үнэн" гэж авсан бол `basePrice(6) == 0` гэж хүлээгдэх утгыг буруу бичих байлаа. Нэг алдаа олон тестийг унагааж болох тул (3-р алдаа 4 тестийг) унасан тестийн тоо биш, кодын байрлалаар алдааг тоолох хэрэгтэйг ойлгов. Засвар бүрийг тусдаа commit-оор хийснээр CI-ийн Checks дээр 6 → 5 → 4 → 0 унасан тест гэсэн явц харагдаж, алдаа бүрийн засвар баталгаажсан. Бодит ажилд энэ урсгалыг — спецификациас EP/BVA хүснэгт гаргах, тестийг кодоос өмнө бичих, хамгаалагдсан `main` ба ногоон CI-тай PR, хамралтаас гадна mutation score-ийг хэмжих — шинэ функц болон алдааны засвар бүрд хэрэглэнэ.

