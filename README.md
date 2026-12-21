# lab4_kitpo — модульное тестирование метода сортировки (л.р.4)

Л.р.4 «Модульное тестирование. Разработка тестового покрытия. Тестирование производительности».
Тестируется метод сортировки `SinglyLinkedList.sort(comp)` (сортировка слиянием с перестановкой
ссылок), скопированный без изменений из `lab3_kitpo` (л.р.3, вариант СД 5, ТД 10).

## Быстрый старт (ВАЖНО: не-ASCII пути)

Тестовый воркер Gradle падает с `Could not find or load main class
worker.org.gradle.process.internal.worker.GradleWorkerMain`, если в его classpath есть кириллица.
На этой машине не-ASCII и путь проекта, и `GRADLE_USER_HOME`, поэтому оба заменены ASCII-путями
(подробности — в `gradle.properties` и §«Риски» в `TODO.md`).
`-Dfile.encoding=UTF-8` и `-Dsun.jnu.encoding=UTF-8` проблему **не** решают (проверено).

* проект — **реальный каталог** `C:\lab4_ascii` (копия рабочей копии со своим `.git`);
  junction для проекта **не работает** (IDEA канонизирует путь — см. ниже);
* `GRADLE_USER_HOME` — junction `C:\gradle-home → C:\Users\Руслан\.gradle`
  (для Gradle user home junction годится: его путь попадает в classpath строкой как есть).

```powershell
# C:\lab4_ascii — реальный каталог (не ссылка); проверить:
Get-Item C:\lab4_ascii | Select-Object LinkType      # должно быть пусто

# один раз создать junction для Gradle user home (без прав администратора):
New-Item -ItemType Junction -Path C:\gradle-home -Target C:\Users\Руслан\.gradle

# далее все Gradle-задачи — через хелпер:
scripts\gradlew-ascii.cmd test        # 54 модульных теста (без perf)
scripts\gradlew-ascii.cmd perfTest    # производительность и память
scripts\gradlew-ascii.cmd build       # сборка + jacocoTestReport
powershell -ExecutionPolicy Bypass -File scripts\run-mutants.ps1   # прогон 9 мутантов
```

В IntelliJ IDEA открывать проект по ASCII-пути `C:\lab4_ascii` (реальный каталог) — иначе кнопка Run
у теста упадет по той же причине.

## Запуск тестов из UI IntelliJ IDEA (кнопка Run у теста)

Симптом: IDEA из UI запускает не тесты, а делегирует их Gradle
(`:test --tests com.example.lab3_kitpo.FunctionalSortTest`), и прогон падает с
`java.lang.ClassNotFoundException: com.example.lab3_kitpo.FunctionalSortTest`
(в дереве тестов — `Unable to load class 'com.example.lab3_kitpo.FunctionalSortTest'`).

Причина: Gradle передаёт classpath тестового воркера (и JUnit-раннеру) **через @argfile**,
а JVM читает @argfile в системной ANSI-кодировке (на этой машине cp1251). Кириллица
в путях classpath (`C:\Users\Руслан\...`) превращается в мусор → класс не находится.
Проверено экспериментально:

| Как передан classpath | Результат |
|---|---|
| `java -cp "C:\Users\Руслан\...\build\classes\kotlin\test" com.example...FunctionalSortTest` | класс **найден** |
| тот же `-cp` внутри `@argfile` (UTF-8) | `Could not find or load main class` |
| `gradlew.bat test` из `C:\Users\Руслан\IdeaProjects\lab4_kitpo` | `ClassNotFoundException` |
| `gradlew.bat test` из `C:\lab4_ascii` | BUILD SUCCESSFUL, тесты идут |
| `gradlew.bat test` из `C:\Users\Руслан\...`, но `buildDir=C:\lab4_ascii\build` и `GRADLE_USER_HOME=C:\gradle-home` | BUILD SUCCESSFUL (кириллица осталась только в рабочем каталоге) |
| то же, но `GRADLE_USER_HOME` по умолчанию (`C:\Users\Руслан\.gradle`) | `Could not write standard input to Gradle Test Executor 1` — воркер не стартует |

`-Dfile.encoding=UTF-8` / `-Dsun.jnu.encoding=UTF-8` (и для демона, и для воркера) не помогают.
Ломает кириллица именно в элементах **classpath** (классы проекта и jar-зависимости из Gradle user home),
а не рабочий каталог процесса: при ASCII-путях в classpath запуск идёт даже из кириллического каталога.

**Почему для проекта нужен реальный каталог, а не junction.** Junction `C:\lab4_ascii →
C:\Users\Руслан\IdeaProjects\lab4_kitpo` проблему не решает: IDEA канонизирует путь и получает кириллицу
обратно (`File.getCanonicalFile` → `C:/Users/Руслан/IdeaProjects/lab4_kitpo`). Проверено 21.12.2026 на
таком junction-проекте:

* в `idea.log` у проекта **два разных пути**: открыт как `lab4_ascii`, а модель и индексы —
  `project lab4_kitpo`, файлы `C:/Users/Руслан/IdeaProjects/lab4_kitpo/...`;
* IDEA переписывает `.idea/gradle.xml`, дописывая `<option name="modules">` со
  `$USER_HOME$/IdeaProjects/lab4_kitpo`, и стирает `serviceDirectoryPath`;
* `src/test/kotlin` оказывается **вне content root**: у тестов пропадают gutter-значки Run
  (`File is outside project content roots`), а запуск из UI снова падает с
  `Unable to load class 'com.example.lab3_kitpo.FunctionalSortTest'`.

Поэтому `C:\lab4_ascii` — настоящий каталог. После переезда (junction → реальный каталог) IDEA нужно
один раз пересинхронизировать модель Gradle: окно `Gradle` → **Reload All Gradle Projects**
(или `File → Close Project` и открыть `C:\lab4_ascii` заново). После этого gutter-значки появляются,
и `:test --tests ...` из UI проходит (проверено: 25 тестов, 0 падений).

**Вариант 1 — штатный (делегирование Gradle остаётся):**

1. `File → Open…` → открыть `C:\lab4_ascii` (реальный каталог), а не
   `C:\Users\Руслан\IdeaProjects\lab4_kitpo`.
2. `Settings → Build, Execution, Deployment → Build Tools → Gradle`:
   * `Distribution`: `Wrapper` (Gradle 9.6.0);
   * `Gradle user home`: `C:\gradle-home` (иначе воркер вообще не стартует:
     `Could not find or load main class ...GradleWorkerMain`);
   * `Gradle JVM`: JDK 21 (Temurin 21 установлен; в проекте `kotlin { jvmToolchain(21) }`).

   В `.idea/gradle.xml` эти два значения хранятся как `serviceDirectoryPath=C:/gradle-home`
   и `gradleJvm=temurin-21` — они уже прописаны в репозитории, так что после открытия
   `C:\lab4_ascii` настройки подхватываются сами (проверить: Settings → Gradle).
3. Run с gutter'а у теста/класса — IDEA выполнит `:test --tests ...` уже по ASCII-путям,
   прогон совпадёт с `scripts\gradlew-ascii.cmd test`.

**Вариант 2 — быстрый (путь проекта не меняем):**

`Settings → Build, Execution, Deployment → Build Tools → Gradle → Run tests using: IntelliJ IDEA`
(вместо `Gradle`). Тогда тесты запускает собственный JUnit-раннер IDEA: он передаёт classpath
прямо в командной строке, а в таком виде кириллица работает. Ограничения: не применяется
`excludeTags("perf")` (это настройка Gradle-таска `test`) и Gradle-отчёт JaCoCo при таком
запуске не обновляется — покрытие в этом случае показывает сама IDEA.

## Структура тестов

```
src/test/kotlin/com/example/lab3_kitpo/
├── support/
│   ├── IntValue.kt             тестовый ТД: int + числовой компаратор (читаемые кейсы)
│   ├── SortAssertions.kt       assertSorted / assertSameContent: печать первого расхождения
│   ├── PrintResult.kt          TestWatcher: PASS/FAIL для каждого теста в консоль
│   └── CountingComparator.kt   программный счетчик вызовов compare (трудоемкость)
├── SmokeTest.kt                2 теста: проверка инфраструктуры          @Tag absent
├── StructuralSortTest.kt      20 тестов: операторы, условия, пути        @Tag("structural")
├── FunctionalSortTest.kt      25 тестов: 10 обязательных кейсов, границы @Tag("functional")
├── GreyBoxSortTest.kt          7 тестов: свойства реализации             @Tag("greybox")
└── PerformanceTest.kt          5 тестов: время и память                  @Tag("perf")
```

Итого **54 модульных теста** + 5 тестов производительности (в обычный `test` не входят).

| Этап задания | Класс | Что покрыто |
|---|---|---|
| Структурное тестирование | `StructuralSortTest` | `sort`: `head?.next == null`; `mergeSort`: рекурсивное дно; `middle`: все три комбинации `fast != null && fast.next != null`; `merge`: `last == null`, обе ветки `<= 0`, выход из цикла по левому/правому подсписку, `rest`; длины 0/1/2/3/4/5/6/7/8, прям/обрат/случайный порядок, повторы |
| Функциональное тестирование | `FunctionalSortTest` | ровно 10 обязательных случаев задания, границы (пусто, 1, 2, 2^k−1, 2^k, 2^k+1, повторы в начале/конце, отрицательные, границы `Int`), свойство на 200 случайных наборах (фиксированный seed), независимость от ТД (`StringType`, `IntegerBitSet`) |
| Полупрозрачный ящик | `GreyBoxSortTest` | устойчивость на равных `IntValue` и на множествах равной мощности; корректность `tail` после сортировки; идемпотентность; сохранение объектов данных (идентичность); число сравнений ~ n·log₂n |
| Производительность и память | `PerformanceTest` | медиана 5 замеров (3 прогрева + глобальный прогрев JIT) для n = 500…64000; трудоемкость по счетчику сравнений; память по куче и `jol` |

## Результаты прогонов

```powershell
scripts\gradlew-ascii.cmd test     # BUILD SUCCESSFUL, 54 PASSED / 0 FAILED
scripts\gradlew-ascii.cmd perfTest # BUILD SUCCESSFUL, 5 PASSED / 0 FAILED
```


## Покрытие JaCoCo (методы сортировки)

Отчет: `build/reports/jacoco/test/html/index.html` (XML рядом). Снято на 54 тестах:

| Метод | Инструкции | Ветви |
|---|---|---|
| `sort` | 34/36 (94,4%) | 7/8 |
| `mergeSort` | 34/36 (94,4%) | 3/4 |
| `middle` | 24/24 (100%) | 4/4 (100%) |
| `merge` | 59/59 (100%) | 9/10 |
| локальный `append` | 18/18 (100%) | 2/2 (100%) |
| **итого по сортировке** | **169/173 = 97,7%** | **25/28 = 89,3%** |

Три непокрытые ветви — **недостижимая защита**, что задокументировано в отчете:

1. `sort`: `last?.next` при `last == null` — `last = head`, а `head` непуст (иначе выход раньше);
2. `mergeSort`: `node == null` — метод никогда не вызывается с пустым узлом;
3. `merge`: `rest == null` — после цикла хотя бы одна половина непуста.

Класс целиком — 48,6% инструкций: методы `get`, `insert`, `remove`, `firstThat`, `toString`,
`isEmpty`, `checkIndex` вне рамок л.р.4 (задание требует тесты только для метода сортировки).

## Внесение дефектов (9 мутантов)

Все 9 мутантов обнаружены. Таблица: `docs/mutants/summary.md`, логи: `docs/mutants/<id>.txt`,
патчи: `docs/mutants/<id>.patch`. Воспроизведение: `scripts\run-mutants.ps1`.
Число упавших тестов — из итоговой строки Gradle «54 tests completed, M failed»
(всего 54 модульных теста).

| id | этап | дефект | упало тестов |
|---|---|---|---|
| S1 | структурный | `<= 0` -> `< 0` (теряется устойчивость) | 2 |
| S2 | структурный | удалено дописывание остатка `append(rest)` | 47 |
| S3 | структурный | в `middle` одинарный шаг `fast` | 2 |
| F1 | функциональный | сравнение `>= 0` (обратный порядок) | 40 |
| F2 | функциональный | `head = mergeSort(...)` без присваивания | 34 |
| F3 | функциональный | `mergeSort` возвращает только правую половину | 48 |
| G1 | полупрозрачный | `tail` не пересчитывается после сортировки | 2 |
| G2 | полупрозрачный | перепутаны аргументы компаратора | 40 |
| G3 | полупрозрачный | `rest = left` вместо `left ?: right` | 31 |

Наблюдение для отчета: S1 (замена `<=` на `<`) ловят **только** тесты устойчивости из
полупрозрачного ящика — функциональные тесты его не видят; G1 ловят только тесты `tail`.

## Производительность и память (n = 500 … 64000)

| n | медиана, мс | t/(n·log₂n), нс | сравнений | сравнений/(n·log₂n) |
|---|---|---|---|---|
| 500 | 0,044 | 9,82 | 3 884 | 0,866 |
| 1 000 | 0,101 | 10,13 | 8 773 | 0,880 |
| 2 000 | 0,216 | 9,86 | 19 554 | 0,892 |
| 4 000 | 0,498 | 10,39 | 43 118 | 0,901 |
| 8 000 | 1,097 | 10,57 | 94 202 | 0,908 |
| 16 000 | 2,896 | 12,96 | 204 434 | 0,915 |
| 32 000 | 5,297 | 11,06 | 440 847 | 0,921 |
| 64 000 | 14,373 | 14,07 | 945 693 | 0,926 |

- Среднее отношение `t(2n)/t(n) = 2,35` (для n·log₂n ожидается ≈2,1; для n² было бы 4).
- Число сравнений растет как 0,87–0,93·n·log₂n — квадратичного поведения нет.

Память (после `System.gc()`, `Runtime`):

| n | объектов данных | узлов | байт | байт/элемент |
|---|---|---|---|---|
| 10 000 | 10 000 | 10 000 | 400 024 | 40,00 |
| 20 000 | 20 000 | 20 000 | 800 024 | 40,00 |
| 40 000 | 40 000 | 40 000 | 1 602 360 | 40,06 |
| 80 000 | 80 000 | 80 000 | 3 207 032 | 40,09 |

`jol` (`GraphLayout`): `IntValue` = 16 байт, `Node` (узел + элемент данных) = 40 байт,
список из одного элемента = 64 байта.

## Артефакты

| Что | Где |
|---|---|
| Отчет JUnit (HTML) | `build/reports/tests/test/index.html` |
| Покрытие JaCoCo | `build/reports/jacoco/test/html/index.html` |
| Логи мутантов и патчи | `docs/mutants/` |
| Логи полных прогонов (доказательства) | `docs/logs/` (`tests-all-54.txt`, `tests-functional.txt`, `perfTest.txt`) |
| Дамп исходников (main + test) | `project_dump.txt` |
| План работ по батчам | `TODO.md` |

## Границы

Тестируется только метод сортировки (как требует задание). Оконное приложение, сериализация и
операции над множеством тестами не покрываются; JavaFX-инструментарий в тестах не запускается.
Временные замеры выполняются с прогревом и медианой, но остаются «грязным» временем на общей
машине — для отчета важны порядок роста и коэффициент, а не абсолютные миллисекунды.
