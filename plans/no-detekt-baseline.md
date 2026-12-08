# Код KotestKit без бейзлайна

**Цель:** привести код KotestKit к стандарту так, чтобы в бейзлайне detekt не осталось ни одной записи и все четыре файла бейзлайна удалились.
**Архитектура:** семь блоков PR по смыслу: форма публичного API (ядро, serialization), спеки, тесты serialization, примеры README. Каждая задача оставляет свои файлы без находок detekt, включая форму, и пересоздаёт бейзлайн; блок, который опустошает бейзлайн набора, удаляет его файл. Исправляем по банку всё, что можно; точечный `@Suppress` по KT-DOC-7 — только из согласованного списка.
**Стек:** Kotlin (JVM 17), Kotest 6.2.6, KotestKit, kotlinx.serialization, detekt + ktlint (конфиг стандарта `conventions-1.0.2`), Kover.

---

## Ограничения
- Не трогать: имена, сигнатуры и пакеты публичного API — ui-design-system живёт на 2.2.0; меняются только фасады `…Kt` (разнесение по файлам, решено на груминге).
- Не трогать: конфиг detekt стандарта — другой репозиторий (`conventions-1.0.2.jar`).
- Порог Kover 100% (`build.gradle.kts:44`) не снижается.
- Временная правка сборки для автоисправления detekt не коммитится.
- `@Suppress` — только из согласованного списка (раздел «Обзор решения»); новое место — остановиться и спросить.
- #58 (README) идёт после #61 — решение пользователя при плане.
<!-- Упёрся в ограничение — остановись, новый круг обсуждения с пользователем. -->

## Обзор
- Что реализуется: все 904 записи бейзлайна detekt (`detekt-baseline-main.xml` 172, `detekt-baseline-test.xml` 364, `serialization/detekt-baseline-main.xml` 280, `serialization/detekt-baseline-test.xml` 88) исправлены или подавлены по согласованию; файлы бейзлайна удалены.
- Какую проблему решает, что даёт: код библиотеки соответствует стандарту, который она сама задаёт для тестов; новое нарушение в любом файле роняет сборку без исключений.
- Как встраивается: правки кода и тестов без изменения поведения; публичный API прежний.
- Критерии цели:
  - `./gradlew check` зелёный в обоих модулях; файлов `detekt-baseline-*.xml` нет;
  - число тестов до и после совпадает: 114 (ядро 94, serialization 20; замер 2026-12-08);
  - Kover 100% в обоих модулях;
  - `ReadmeSyncSpec` проходит; smoke-сборка проходит;
  - каждый `@Suppress` в коде — из согласованного списка «Обзор решения», других нет.

## Контекст
- Задействованные файлы:
  - `src/main/kotlin/io/github/nakulov/kotestkit/` — `ShouldReturnTestExt.kt` (355 строк, 30 функций), `GivenExt.kt` (16 функций), `ShouldThrowTestExt.kt` (12 функций), `Case.kt`, `CaseExt.kt`, `BehaviorSpecExt.kt`, `TestReport.kt` (`callSite`, `displayValue`), `ContainerScopeExt.kt` (`leafTest`, без находок)
  - `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/` — `JsonTestScope.kt` (68 заглушек-членов), `JsonTest.kt`, `CallSite.kt`, `WithJson.kt`, `DefaultTestJson.kt`
  - тесты ядра: `ShouldReturnTestExtSpec.kt` (652 строки, 33 теста), `ShouldThrowTestExtSpec.kt` (428, 24), `GivenExtSpec.kt` (2), `testing/RunSpecSpec.kt` (8), `readme/*` (`ReadmeSyncSpec` 1, `FragmentsExample` 17, `GreeterTest` 1, `OrderServiceTest` 1, `UserDtoTest` 3, `UserSamplesTest` 2, `PaymentDtoTest` 2)
  - тесты serialization: `JsonTestScopeSpec.kt` (17), `WithJsonSpec.kt` (3), `JsonTestScopeSpecData.kt`
  - `README.md` — блоки ```` ```kotlin ```` сверяет `ReadmeSyncSpec` с файлами `readme/`
- Паттерны:
  - `TestReport.kt:10` — `LIBRARY_CLASSES` перечисляет фасады библиотеки на пути от вызова до регистрации; разнесение файлов меняет имена фасадов — список обновляется в той же задаче.
  - Спеки-проверки KotestKit прогоняют вложенную спеку (`runBehaviorSpec`, `runStringSpec` из `src/testFixtures/.../RunSpec.kt`) и сверяют отчёт.
  - `nextLine()` в спеках — `Throwable().stackTrace[2]`: кадры — сама функция, синтетический `access$nextLine` (закрытая функция файла), вызвавшая лямбда.
- Зависимости: конфиг стандарта — `LargeClass: allowedLines: 250`, `FunctionSignature: forceMultilineWhenParameterCountGreaterOrEqualThan: 3`, `TooManyFunctions` порог 11, `LongParameterList` порог функции 6 (по умолчанию detekt). Kotest 6.2.6: `When(name, test)`, `Then(name, test)`, `given(name, test)`, `withContexts(first, second, vararg rest, test)` — сверено по исходникам.
- Задачи Gradle бейзлайна: `detektBaselineMain`, `detektBaselineTest`, `:serialization:detektBaselineMain`, `:serialization:detektBaselineTest`.

## Структура файлов
Ядро, основной код (`src/main/kotlin/io/github/nakulov/kotestkit/`):
- Создать: `ReturnTest.kt` — регистрация теста на значение: `internal fun <Output> returnTest(expected: Output, options: TestOptions, vararg inputs: Any?, test: suspend TestScope.() -> Output): TestDefinition`
- Изменить: `ShouldReturnTestExt.kt` — только перегрузки `AbstractSpec.shouldReturnTest`
- Создать: `ShouldReturnTestContainerExt.kt` — перегрузки `ContainerScope.shouldReturnTest`
- Создать: `ShouldReturnTestForbiddenExt.kt` — заглушки `TestScope.shouldReturnTest`
- Изменить: `GivenExt.kt` — только рабочие `BehaviorSpecRootScope.withGivens`
- Создать: `GivenForbiddenExt.kt` — заглушки `TestScope.withGivens`
- Изменить: `ShouldThrowTestExt.kt` — построители `throws*Test` и перегрузки `AbstractSpec`
- Создать: `ShouldThrowTestContainerExt.kt` — перегрузки `ContainerScope.shouldThrow*Test`
- Создать: `ShouldThrowTestForbiddenExt.kt` — заглушки `TestScope.shouldThrow*Test`
- Изменить: `Case.kt` — `@Suppress("OneClassPerFile")` у `Case2`…`Case8`
- Изменить: `CaseExt.kt` — `@Suppress("LongParameterList")` у `case` 6–8, именованные аргументы
- Изменить: `BehaviorSpecExt.kt:7` — `@Suppress("FunctionNaming")`, именованные литералы
- Изменить: `TestReport.kt:10`, `:40` — новые фасады, стек через `StackWalker`

Serialization, основной код (`serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/`):
- Изменить: `JsonTestScope.kt` — подавления заглушек и класса, именованные аргументы
- Изменить: `JsonTest.kt` — подавления `LongParameterList`, `UNCHECKED_CAST`, `catch`; именованные литералы
- Изменить: `CallSite.kt` — `StackWalker`, именованные группы
- Изменить: `WithJson.kt:15`, `:19` — подавление заглушек
- Изменить: `DefaultTestJson.kt:7-11` — одиночные пробелы

Тесты ядра (`src/test/kotlin/io/github/nakulov/kotestkit/`):
- Создать: `NextLine.kt` — номер строки после вызова (исключение KT-TEST-6)
- Создать: `FirstFrame.kt` — первый кадр стека упавшего теста как `файл:строка` (исключение KT-TEST-6)
- Создать: `Color.kt`, `User.kt`, `Repo.kt`, `Holder.kt`, `ThrowingToString.kt`, `CyclicToString.kt` — значения для `TestReportSpec`
- Создать: `TestReportSpec.kt` — показ значения в имени
- Создать: `ReturnTestSpec.kt` — имя по умолчанию и место вызова
- Создать: `ShouldReturnTestContainerExtSpec.kt`, `ShouldReturnTestContainerExtSpecData.kt` — тесты контейнера, имена по умолчанию
- Создать: `ShouldReturnTestOptionsSpec.kt`, `ShouldReturnTestOptionsSpecData.kt` — `TestOptions` корня доходят до Kotest
- Изменить: `ShouldReturnTestExtSpec.kt` — тесты корня на `BehaviorSpec`
- Создать: `ShouldThrowTestContainerExtSpec.kt` — тесты контейнера
- Создать: `ShouldThrowTestOptionsSpec.kt`, `ShouldThrowTestOptionsSpecData.kt` — `TestOptions` корня доходят до Kotest
- Изменить: `ShouldThrowTestExtSpec.kt` — тесты корня на `BehaviorSpec`
- Изменить: `GivenExtSpec.kt`; Создать: `GivenExtSpecData.kt` — ожидаемые аргументы и имена литералами
- Изменить: `testing/RunSpecSpec.kt` — на `BehaviorSpec`

Тесты serialization (`serialization/src/test/kotlin/io/github/nakulov/kotestkit/serialization/`):
- Создать: `UserDto.kt`, `Profile.kt`, `Role.kt`, `SizeDto.kt`, `TagsDto.kt`, `Component.kt`, `Text.kt`, `UnknownComponent.kt`, `Point.kt`, `PointAsArray.kt` — тестовые модели и сериализатор, `internal`
- Изменить: `JsonTestScopeSpecData.kt` — `makeComponentJson()`, `makeFullUser()`
- Создать: `NextLine.kt`, `FirstFrame.kt` — как в ядре (отдельный модуль)
- Изменить: `JsonTestScopeSpec.kt`, `WithJsonSpec.kt` — на `BehaviorSpec`

Примеры README (`src/test/kotlin/io/github/nakulov/kotestkit/readme/`):
- Удалить: `FirstTestExample.kt` → Создать: `Greeter.kt`, `GreeterSpec.kt`
- Удалить: `DependencyCallsExample.kt` → Создать: `Order.kt`, `OrderRepository.kt`, `OrderService.kt`, `OrderServiceSpec.kt`
- Изменить: `FragmentsExample.kt` → Создать: `TaxRates.kt`, `TaxCalculator.kt`, `TaskQueue.kt`, `Discount.kt`, `GetPricePerKilo.kt`
- Удалить: `JsonExample.kt` → Создать: `UserDto.kt`, `UserDtoSpec.kt`, `UserSamplesSpec.kt`, `PaymentDto.kt`, `BigDecimalSerializer.kt`, `AppModule.kt`, `PaymentDtoSpec.kt`
- Изменить: `ReadmeSyncSpec.kt` — на `BehaviorSpec`
- Изменить: `README.md` — блоки по одному классу, примеры в форме банка

Бейзлайн:
- Пересоздаётся в каждой задаче; удаляется блоком, который его опустошает: `detekt-baseline-main.xml` — PR 1, `serialization/detekt-baseline-main.xml` — PR 2, `serialization/detekt-baseline-test.xml` — PR 5, `detekt-baseline-test.xml` — PR 7.

## Прогресс
- `[x]` — сразу после завершения; ➕ — новая задача (только с согласия пользователя); ⚠️ — проблема или блокер.
- Отклонение от объёма — обнови план. Всё — не молча: сообщай пользователю.
- План синхронен с фактической работой.

## Обзор решения
- Подход и архитектура: из груминга (#61, журнал `plans/journal/groom-61.md`) — исправлять по банку всё, что можно; точечный `@Suppress` по KT-DOC-7 только для неисправимого по смыслу; опустевшие бейзлайны удалить.
- Решения:
  - Согласованные `@Suppress` (полный список; других нет):
    - заглушки `@Deprecated(ERROR)` (`GivenForbiddenExt`, `ShouldReturnTestForbiddenExt`, `ShouldThrowTestForbiddenExt`, `WithJson`, члены `JsonTestScope`) — `UnusedParameter`; у заглушек с 6+ параметрами вместе с `LongParameterList`, у `Given`/`Context` — вместе с `FunctionNaming`; одна аннотация на функцию — груминг 2/6;
    - перегрузки по числу входов (`shouldReturnTest` 3–8 входов у `AbstractSpec` и `ContainerScope`, `case` 6–8) — `LongParameterList` — груминг 2/6;
    - `Case2`…`Case8` — `OneClassPerFile` — груминг 2/6;
    - `` `when` `` в `BehaviorSpecExt` — `FunctionNaming` — груминг 2/6;
    - класс `JsonTestScope` — `TooManyFunctions` (груминг 2/6) и `LargeClass` (изменено при плане, решение пользователя: после переноса параметров по KT-FMT-10 класс ≈ 500 строк при пороге 250, причина та же — заглушки обязаны быть членами);
    - класс `ReturnTestSpec` — `LargeClass` (изменено при плане, решение пользователя 2026-12-08: 8 тестов с проверкой 0–8 входов ≈ 295 строк кода при пороге 250; спеку не делить — тесты проверяют один файл, `ReturnTest.kt`);
    - класс `JsonTestScopeSpec` — `LargeClass` (изменено при плане, решение пользователя: 17 тестов по шаблону > 250 строк кода; спеку не делить — тесты проверяют один файл, `JsonTestScope.kt`);
    - класс `GivenExtSpec` — `LargeClass` (изменено при плане, решение пользователя: тесты 1–8 входов и заглушек ≈ 300 строк кода при пороге 250; спеку не делить — тесты проверяют один файл, `GivenExt.kt`);
    - `JsonTest`: `decodeTest`, `encodeTest`, два `roundTripTest` с `@PublishedApi` и закрытый `roundTripTest` — `LongParameterList` (изменено при плане, решение пользователя: это не перегрузки по числу входов; сигнатура `@PublishedApi` встроена в код потребителя);
    - `catch` в `JsonTest.register` — `TooGenericExceptionCaught` — груминг 5/6;
    - компилятор, были до задачи, теперь с комментарием-причиной (изменено при плане, ревью В3): `UNCHECKED_CAST` у `encodeTest` и закрытого `roundTripTest` в `JsonTest`, `DEPRECATION` у заглушки `add(test: RootTest)` в `JsonTestScope`.
  - Разнесение по файлам (`TooManyFunctions`, груминг 2/6): рабочие перегрузки по получателю, заглушки — в `…ForbiddenExt.kt`; закрытые помощники `shouldReturnTest` — в `ReturnTest.kt`, иначе в `ShouldReturnTestExt.kt` 12 функций при пороге 11.
  - Строка вызова — `StackWalker` вместо `Throwable().stackTrace` в коде (груминг 5/6); в тестах `nextLine()` — `Throwable(/* message = */ "x")` (груминг 5/6, «тесты: `Throwable("x")`»).
  - Спеки — `BehaviorSpec` по шаблону «Технические детали»; большие делятся по файлу кода, который проверяют (KT-TEST-1); тесты `TestOptions` — `ShouldReturnTestOptionsSpec`, `ShouldThrowTestOptionsSpec`: отступление от KT-TEST-1 — `LargeClass` не даёт держать их в спеке корня (груминг 3/6 «разбить по темам < 250 строк»).
  - Тестовые данные — по банку (изменено при плане, ревью В5): ожидаемые значения — литералами в `make…` файла `<Спека>SpecData.kt` (KT-TEST-2, KT-TEST-3, KT-TEST-5); без ссылок `::` на чужие функции (KT-FUN-2); `nextLine()` и `firstFrame()` — отдельными файлами с комментарием «Исключение KT-TEST-6».
  - Тестовые модели и вспомогательные классы — по своим файлам, `internal` (KT-NAME-3, KT-CLASS-6). `UserDto.nickname` в тестах serialization остаётся обязательным `String?` без `= null` — отступление от KT-CLASS-7: тест «DefaultTestJson: … отсутствующее nullable-поле читаются» проверяет, что `explicitNulls = false` читает именно поле без значения по умолчанию.
  - Примеры README: блок с несколькими классами делится на блоки по одному классу с подписью; блок = файл `readme/<Класс>.kt` (груминг 3/6); примеры приходят к форме из банка (`kotest-kit.md` KT-KIT-2, KT-KIT-8, KT-KIT-10, KT-KIT-11, KT-KIT-12): классы тестов — `…Spec`, `getPricePerKilo` (KT-NAME-9) — изменено при плане, ревью М3, М4.
  - Форма (переносы, висячие запятые, длина строки) — в задаче, которая меняет файл, а не отдельным блоком в конце (изменено при плане, ревью В1: иначе при живом бейзлайне нельзя проверить, что файлы задачи чистые). Автоисправление detekt — инструмент шага «Detekt задачи».
- Как вписывается в систему: поведение библиотеки не меняется; меняются фасадные классы `…Kt` (потребителю — пересборка).
- Обратная совместимость: исходная — нужна и сохраняется (имена, сигнатуры, пакеты); бинарная по фасадам — не нужна: потребитель пересобирается (груминг, «касается выпуска»).
- Запасной: автоисправление detekt не работает ни с `--auto-correct`, ни с временной настройкой `autoCorrect` — форма правится вручную по отчёту detekt; переходим, если оба способа дают ошибку запуска.
- Отклонено:
  - «без `@Suppress` вообще» — правила диктовали бы форму API (груминг 2/6);
  - `@file:Suppress` — KT-DOC-7 запрещает подавление на файле, глушит правило для будущих функций (груминг 2/6);
  - `ignoreAnnotated: ['Deprecated']` в конфиге стандарта — правка в другом репозитории, правило слепнет и на `WARNING` (груминг 2/6);
  - «входы одним `Case`», «API до 2 входов» — ломает API (груминг 2/6);
  - `Case1`…`Case8` по файлам или в подпакет — решение владельца (груминг 2/6);
  - заглушки `JsonTestScope` по интерфейсам — `TooManyFunctions` на интерфейсах всё равно подавляется, +4 публичных супертипа (решено при плане);
  - `JsonTest` как расширение `JsonTestScope` — меняет бинарную сигнатуру `@PublishedApi` (решено при плане);
  - `Throwable("поиск строки вызова")` в коде — сообщение только ради правила (груминг 5/6);
  - блок README по нескольким файлам — хрупкая склейка в `ReadmeSyncSpec` (груминг 3/6);
  - автоформат отдельным последним блоком (груминг 6/6) — заменён формой в задаче (ревью В1);
  - KT-FMT-5 у заглушек `: Unit = error(…)` — правило ревью, бейзлайн его не держит; вне объёма #61.

## Технические детали
- **Комментарии-причины** (KT-DOC-7, строкой над `@Suppress`; не длиннее 120 символов с отступом члена класса), дословно:
  - заглушка: `// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.`
  - заглушка с 6+ параметрами: `// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.`
  - заглушка `Given`/`Context`: `// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; имя повторяет DSL Kotest.`
  - заглушка `add(test: RootTest)` — две строки: `// Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.` и `// DEPRECATION: перекрывает устаревший add(RootTest) из Kotest.`
  - перегрузка: `// Перегрузка по числу входов: каждый вход — отдельный параметр.`
  - `Case2`…`Case8`: `// Семейство по числу аргументов — в одном файле.`
  - `` `when` ``: `// Имя повторяет DSL Kotest.`
  - `JsonTestScope`: `// Заглушки — члены класса: только член приёмника перекрывает функции спеки, вынести их нельзя.`
  - `JsonTest` `@PublishedApi`: `// @PublishedApi: сигнатура встроена в код потребителя, сократить параметры — сломать собранные спеки.`
  - `JsonTest` закрытый `roundTripTest`: `// Общая часть двух @PublishedApi перегрузок: параметры приходят из их сигнатур как есть.`
  - `UNCHECKED_CAST` (вторая строка над той же аннотацией): `// UNCHECKED_CAST: сериализатор приходит как KSerializer<*>, тип значения знает только вызывающий код.`
  - `ReturnTestSpec`: `// Восемь тестов с проверкой 0–8 входов: спека одного файла ReturnTest.kt, делить нельзя.`
  - `catch` в `JsonTest`: `// Ловим и AssertionError: место вызова — к любому падению теста, исключение летит дальше.`
- **Шаблон спеки на `BehaviorSpec`** (KT-KIT-1, KT-KIT-2; тело проверки не меняется):
  ```kotlin
  // было
  "<имя>" {
      <подготовка>
      val run = <прогон вложенной спеки>
      <проверки>
  }

  // стало
  given(name = "<имя>") {
      <подготовка>
      `when` {
          val run = <прогон вложенной спеки>
          then {
              <проверки>
          }
      }
  }
  ```
  - `when` и `then` — из KotestKit: `import io.github.nakulov.kotestkit.then`, `` import io.github.nakulov.kotestkit.`when` ``; `import io.kotest.core.spec.style.StringSpec` → `import io.kotest.core.spec.style.BehaviorSpec`.
  - Подготовка — `val` до прогона (например `val seen = mutableListOf<…>()`); нет — `given` содержит только `` `when` ``.
  - Вложенная функция внутри теста (`fun options(name: String) = …`) — `make…` в `<Спека>SpecData.kt` (KT-FUN-3, KT-TEST-3).
  - Полный образец — задачи 21 (`GivenExtSpec`), 22 (`RunSpecSpec`), 25 (`WithJsonSpec`).
- **Исправления detekt в тестах** (по банку, без подавлений):
  - `NoImplicitIt` (KT-FUN-6): `{ it.name }` → `{ test -> test.name }`; `nameFn = { "$it" }` → `nameFn = { case -> "$case" }`; `List(9) { "$it" }` → `List(size = 9) { index -> "$index" }`.
  - `NamedLiteralArgument` (KT-FUN-4): `shouldReturnTest(0) { 0 }` → `shouldReturnTest(expected = 0) { 0 }`; `shouldReturnTest(1, 1) { a -> a }` → `shouldReturnTest(expected = 1, input = 1) { a -> a }`; `TestOptions("0")` → `TestOptions(name = "0")`; `case("1")` → `case(arg1 = "1")`; во вложенной спеке `given("g")` → `given(name = "g")`, `` `when`("w") `` → `` `when`(name = "w") ``, `then("t")` → `then(name = "t")`, `xgiven("g")` → `xgiven(name = "g")`, `context("c")` → `context(name = "c")`, `describe("c")` → `describe(name = "c")`, `feature("c")` → `feature(name = "c")`; `shouldThrowWithMessageTest<T>("x")` → `shouldThrowWithMessageTest<T>(message = "x")`; `error("x")` → `error(message = "x")`; Java-конструктор — комментарием: `AssertionError(/* detailMessage = */ "boom")`, `Throwable(/* message = */ "x")`, `IllegalArgumentException(/* s = */ "x")`.
  - `NamedArguments` (KT-FUN-5): больше трёх аргументов — все с именами: `shouldReturnTest(expected = 3, input1 = 1, input2 = 1, input3 = 1) { a, b, c -> a + b + c }`; `case(arg1 = "1", arg2 = "2", arg3 = "3", arg4 = "4")` (столбцом, KT-FMT-11).
  - `MagicNumber` (KT-CLASS-3): число — именованным аргументом (`List(size = 16) { true }`); иначе — `const val` в `<Спека>SpecData.kt`.
  - `UnsafeCallOnNullableType`: `test.config!!` → `test.config.shouldNotBeNull()` (`import io.kotest.matchers.nulls.shouldNotBeNull`).
  - `UseCheckOrError`: `throw IllegalStateException("x")` → `error(message = "x")`.
  - `TooGenericExceptionThrown`: `throw Exception("x")` → `throw IllegalArgumentException(/* s = */ "x")` — тест проверяет «другой тип», не `IllegalStateException` и не его наследник.
  - `ThrowingExceptionsWithoutMessageOrCause`: `Throwable().stackTrace` → `Throwable(/* message = */ "x").stackTrace` (в `NextLine.kt`).
  - Форма (`ArgumentListWrapping`, `MaxLineLength`, `Wrapping`, `BinaryExpressionWrapping`, `FunctionLiteral`, `ImportOrdering`) — по KT-FMT-10, KT-FMT-11; остаток — шаг «Detekt задачи».
- **Перенос тестов между спеками**: тест ищется по имени (строке `"<имя>" {` в старой спеке), блок README — по подписи перед ним; номера строк в плане не используются — они сдвигаются после первой правки.
- **Шаг «Detekt задачи»** (шаг 5 каждой задачи с кодом), `<набор>` — набор исходников файлов задачи:

  | Файлы | Пересоздать бейзлайн | Бейзлайн |
  |-------|----------------------|----------|
  | ядро, `src/main` | `./gradlew detektBaselineMain` | `detekt-baseline-main.xml` |
  | ядро, `src/test` | `./gradlew detektBaselineTest` | `detekt-baseline-test.xml` |
  | serialization, `src/main` | `./gradlew :serialization:detektBaselineMain` | `serialization/detekt-baseline-main.xml` |
  | serialization, `src/test` | `./gradlew :serialization:detektBaselineTest` | `serialization/detekt-baseline-test.xml` |

  1. Пересоздать бейзлайн набора (таблица), пока файл бейзлайна есть.
  2. `git diff --numstat -- <бейзлайн>` — в первой колонке (добавлено) `0`. Добавленная строка — новое нарушение: найти по ID, исправить, вернуться к п. 1.
  3. Для каждого файла задачи `grep -c ':<Файл>.kt' <бейзлайн>` — `0`. Не `0` — находки остались: автоисправление `./gradlew <задача detekt> --auto-correct` (`detektMain` / `detektTest`, для serialization — `:serialization:detektMain` / `:serialization:detektTest`) после удаления записей файла из бейзлайна; опция не принимается (`Unknown command-line option '--auto-correct'`) — временно `detekt { autoCorrect = true }` в `build.gradle.kts` модуля, запуск, `git restore <файл сборки>`. Автоисправление трогает и чужие файлы — их правки откатываются `git restore <файл>` по списку `git status --short`. Остаток — руками; вернуться к п. 1.
  4. `./gradlew :<модуль>:check` (`:check` — ядро, `:serialization:check`) — `BUILD SUCCESSFUL`.
- **Число тестов**: `./gradlew :clean :test :serialization:clean :serialization:test`, затем `grep -rc '<testcase' build/test-results/test serialization/build/test-results/test` — сумма по спекам равна числу «до»:

  | Было | Тестов | Стало |
  |------|--------|-------|
  | `ShouldReturnTestExtSpec` | 33 | `ShouldReturnTestExtSpec` 8 + `ShouldReturnTestOptionsSpec` 5 + `ShouldReturnTestContainerExtSpec` 9 + `ReturnTestSpec` 8 + `TestReportSpec` 3 |
  | `ShouldThrowTestExtSpec` | 24 | `ShouldThrowTestExtSpec` 9 + `ShouldThrowTestOptionsSpec` 6 + `ShouldThrowTestContainerExtSpec` 9 |
  | `GivenExtSpec` / `RunSpecSpec` | 2 / 8 | те же |
  | `ReadmeSyncSpec` / `FragmentsExample` | 1 / 17 | те же |
  | `GreeterTest` / `OrderServiceTest` | 1 / 1 | `GreeterSpec` / `OrderServiceSpec` |
  | `UserDtoTest` / `UserSamplesTest` / `PaymentDtoTest` | 3 / 2 / 2 | `UserDtoSpec` / `UserSamplesSpec` / `PaymentDtoSpec` |
  | `JsonTestScopeSpec` / `WithJsonSpec` | 17 / 3 | те же |
  | **Итого** | **114** | **114** |
- **Smoke**: `./gradlew publishToMavenLocal`, затем `./gradlew -p smoke test -PkotestkitVersion=2.2.0` — `BUILD SUCCESSFUL`.

## Состав работ
**Шаги реализации** (в этой кодовой базе):
- PR 1: публичный API ядра без находок detekt
  - [x] Задача 1: `shouldReturnTest` — по файлам получателя
  - [x] Задача 2: `withGivens` — заглушки в отдельный файл
  - [x] Задача 3: `shouldThrow*Test` — по файлам получателя
  - [x] Задача 4: `Case`, `case`, `` `when` `` — согласованные подавления
  - [x] Задача 5: `TestReport` — стек через `StackWalker`
  - [x] Задача 6: бейзлайн main ядра удалён
  - [x] Приёмка
- PR 2: API serialization без находок detekt
  - [x] Задача 7: `JsonTestScope` — подавления, именованные аргументы
  - [x] Задача 8: `JsonTest` — подавления, именованные литералы
  - [x] Задача 9: `CallSite` — `StackWalker`, именованные группы
  - [x] Задача 10: `WithJson`, `DefaultTestJson`
  - [x] Задача 11: бейзлайн main serialization удалён
  - [x] Приёмка
- PR 3: спеки `shouldReturnTest` на `BehaviorSpec`
  - [x] Задача 12: помощники стека и значения для показа — по файлам
  - [x] Задача 13: `TestReportSpec`
  - [x] Задача 14: `ReturnTestSpec`
  - [x] Задача 15: `ShouldReturnTestContainerExtSpec`
  - [x] Задача 16: `ShouldReturnTestOptionsSpec`
  - [x] Задача 17: `ShouldReturnTestExtSpec` — корень
  - [x] Приёмка
- PR 4: спеки `shouldThrow*Test`, `withGivens`, `RunSpec` на `BehaviorSpec`
  - [x] Задача 18: `ShouldThrowTestContainerExtSpec`
  - [x] Задача 19: `ShouldThrowTestOptionsSpec`
  - [x] Задача 20: `ShouldThrowTestExtSpec` — корень
  - [x] Задача 21: `GivenExtSpec`
  - [x] Задача 22: `RunSpecSpec`
  - [x] Приёмка
- PR 5: тесты serialization по стандарту
  - [x] Задача 23: тестовые модели по файлам с `@SerialName`
  - [x] Задача 24: `JsonTestScopeSpec`
  - [x] Задача 25: `WithJsonSpec`
  - [x] Задача 26: бейзлайн test serialization удалён
  - [x] Приёмка
- PR 6: примеры ядра в README по стандарту
  - [x] Задача 27: первый тест — `Greeter`, `GreeterSpec`
  - [ ] Задача 28: вызовы зависимостей — `Order`, `OrderRepository`, `OrderService`, `OrderServiceSpec`
  - [ ] Задача 29: `FragmentsExample` и его классы
  - [ ] Задача 30: `ReadmeSyncSpec`
  - [ ] Приёмка
- PR 7: примеры JSON в README по стандарту
  - [ ] Задача 31: `JsonExample` — по файлам
  - [ ] Задача 32: бейзлайн test ядра удалён
  - [ ] Приёмка

**После завершения** (внешнее, без чекбоксов):
- Выпуск (будущая задача как #52): в release notes — фасады `…Kt` разнесены по файлам, потребителю (ui-design-system) нужна пересборка; классы примеров README переименованы в `…Spec`.
- #58 (README) — начинать после слияния long-ветки #61.

## PR 1: публичный API ядра без находок detekt
**Объём:** `src/main/kotlin/io/github/nakulov/kotestkit/` — `ReturnTest.kt`, `ShouldReturnTestExt.kt`, `ShouldReturnTestContainerExt.kt`, `ShouldReturnTestForbiddenExt.kt`, `GivenExt.kt`, `GivenForbiddenExt.kt`, `ShouldThrowTestExt.kt`, `ShouldThrowTestContainerExt.kt`, `ShouldThrowTestForbiddenExt.kt`, `Case.kt`, `CaseExt.kt`, `BehaviorSpecExt.kt`, `TestReport.kt`; `detekt-baseline-main.xml` (удаляется); ≈ 14 файлов (разрешено сверх лимита: одна цель — форма API ядра).

### Задача 1: `shouldReturnTest` — по файлам получателя
- Создать: `src/main/kotlin/io/github/nakulov/kotestkit/ReturnTest.kt` — регистрация теста на значение
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestExt.kt` — только `AbstractSpec`
- Создать: `src/main/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestContainerExt.kt` — `ContainerScope`
- Создать: `src/main/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestForbiddenExt.kt` — заглушки
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/TestReport.kt:9-13` — фасады в `LIBRARY_CLASSES`

- [x] 1. Падающий тест: нового теста нет — красная проверка существующая: тесты `ShouldReturnTestExtSpec` «падение в корне, 0–8 входов: первый кадр стека — файл спеки и строка вызова» и «падение в контейнере, 0–8 входов: …» ловят устаревший `LIBRARY_CLASSES`. Перенести код по файлам (код шага 3, кроме `TestReport.kt`).
  `ReturnTest.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit

  import io.kotest.core.spec.TestDefinition
  import io.kotest.core.test.TestScope
  import io.kotest.matchers.shouldBe

  /** Тест на возвращаемое значение. [inputs] нужны только для имени: [test] уже держит их в замыкании. */
  internal fun <Output> returnTest(
      expected: Output,
      options: TestOptions,
      vararg inputs: Any?,
      test: suspend TestScope.() -> Output,
  ): TestDefinition {
      val site = callSite()
      return leafTest(options, { returnTestName(expected, *inputs) }) {
          checkResult(
              test(),
              expected,
              site,
          )
      }
  }

  /** Имя по умолчанию: `expected 3`, `"ab" -> 99`, `("a", 1, <null>) -> 0`. */
  private fun returnTestName(expected: Any?, vararg inputs: Any?): String {
      val shown = displayValue(expected)
      return when (inputs.size) {
          0 -> "expected $shown"
          1 -> "${displayValue(inputs.single())} -> $shown"
          else -> inputs.joinToString(separator = ", ", prefix = "(", postfix = ") -> $shown") { input ->
              displayValue(input)
          }
      }
  }

  /** Ставит место вызова первым в стек только при несовпадении: падения блока автора и так ведут к своей строке. */
  private fun <Output> checkResult(
      actual: Output,
      expected: Output,
      site: StackTraceElement,
  ) {
      try {
          actual shouldBe expected
      } catch (e: AssertionError) {
          e.stackTrace = arrayOf(site) + e.stackTrace
          throw e
      }
  }
  ```
  `ShouldReturnTestExt.kt` — импорты `io.kotest.core.spec.AbstractSpec`, `io.kotest.core.test.TestScope`; 9 перегрузок. 0–2 входа:
  ```kotlin
  fun <Output> AbstractSpec.shouldReturnTest(
      expected: Output,
      options: TestOptions = TestOptions(),
      block: suspend TestScope.() -> Output,
  ) {
      add(returnTest(expected, options) { block() })
  }

  fun <Output, Input> AbstractSpec.shouldReturnTest(
      expected: Output,
      input: Input,
      options: TestOptions = TestOptions(),
      block: suspend TestScope.(Input) -> Output,
  ) {
      val test = returnTest(
          expected,
          options,
          input,
      ) { block(input) }
      add(test)
  }

  fun <Output, Input1, Input2> AbstractSpec.shouldReturnTest(
      expected: Output,
      input1: Input1,
      input2: Input2,
      options: TestOptions = TestOptions(),
      block: suspend TestScope.(Input1, Input2) -> Output,
  ) {
      val test = returnTest(
          expected,
          options,
          input1,
          input2,
      ) { block(input1, input2) }
      add(test)
  }
  ```
  3–8 входов — с подавлением; 3 входа:
  ```kotlin
  // Перегрузка по числу входов: каждый вход — отдельный параметр.
  @Suppress("LongParameterList")
  fun <Output, Input1, Input2, Input3> AbstractSpec.shouldReturnTest(
      expected: Output,
      input1: Input1,
      input2: Input2,
      input3: Input3,
      options: TestOptions = TestOptions(),
      block: suspend TestScope.(Input1, Input2, Input3) -> Output,
  ) {
      val test = returnTest(
          expected,
          options,
          input1,
          input2,
          input3,
      ) {
          block(
              input1,
              input2,
              input3,
          )
      }
      add(test)
  }
  ```
  4–8 входов — тот же шаблон: параметры `input1`…`inputN`, тип блока `suspend TestScope.(Input1, …, InputN) -> Output`, `returnTest` и `block` с аргументами столбцом.
  `ShouldReturnTestContainerExt.kt` — импорты `io.kotest.core.spec.style.scopes.ContainerScope`, `io.kotest.core.test.TestScope`; те же 9 перегрузок с `suspend fun <…> ContainerScope.shouldReturnTest(…)` и `registerTest(test)` (0 входов — `registerTest(returnTest(expected, options) { block() })`), подавление 3–8 — как выше.
  `ShouldReturnTestForbiddenExt.kt` — импорт `io.kotest.core.test.TestScope`; 9 заглушек, текст сигнатур — из заглушек `TestScope.shouldReturnTest` старого `ShouldReturnTestExt.kt` без изменений, кроме аннотаций и `error`:
  ```kotlin
  // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
  @Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
  @Suppress("UnusedParameter")
  fun <Output> TestScope.shouldReturnTest(
      expected: Output,
      options: TestOptions = TestOptions(),
      block: suspend TestScope.() -> Output,
  ): Unit = error(message = "unreachable")
  ```
  1–2 входа — так же; 3–8 входов — `@Suppress("UnusedParameter", "LongParameterList")` и комментарий заглушки с 6+ параметрами («Технические детали»).
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` — падает: два теста места вызова, первый кадр `ReturnTest.kt:<строка>` или `ShouldReturnTestContainerExt.kt:<строка>` вместо `ShouldReturnTestExtSpec.kt:<строка>`.
- [x] 3. Минимальный код: фасады в `TestReport.kt:9-13`:
  ```kotlin
  /** Классы библиотеки на пути от вызова до регистрации. Сравниваются точно: спеки лежат в тех же пакетах. */
  private val LIBRARY_CLASSES = setOf(
      "io.github.nakulov.kotestkit.TestReportKt",
      "io.github.nakulov.kotestkit.ReturnTestKt",
      "io.github.nakulov.kotestkit.ShouldReturnTestExtKt",
      "io.github.nakulov.kotestkit.ShouldReturnTestContainerExtKt",
  )
  ```
- [x] 4. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/main`; файлы `ReturnTest`, `ShouldReturnTestExt`, `ShouldReturnTestContainerExt`, `ShouldReturnTestForbiddenExt` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «shouldReturnTest разнесён по файлам получателя».

### Задача 2: `withGivens` — заглушки в отдельный файл
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/GivenExt.kt` — только 8 рабочих перегрузок
- Создать: `src/main/kotlin/io/github/nakulov/kotestkit/GivenForbiddenExt.kt` — 8 заглушек и `WITH_GIVENS_MESSAGE`

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — существующий `GivenExtSpec` (2 теста) и `grep` шага 5.
- [x] 2. Запустить `./gradlew :test --tests '*GivenExtSpec*'` до правки — `BUILD SUCCESSFUL`, 2 теста.
- [x] 3. Минимальный код. `GivenExt.kt` — импорты `BehaviorSpecGivenContainerScope`, `BehaviorSpecRootScope`, `io.kotest.datatest.withGivens`; 8 перегрузок `BehaviorSpecRootScope.withGivens` с висячими запятыми; 1 аргумент:
  ```kotlin
  fun <A1> BehaviorSpecRootScope.withGivens(
      nameFn: (Case1<A1>) -> String,
      vararg cases: Case1<A1>,
      test: suspend BehaviorSpecGivenContainerScope.(arg1: A1) -> Unit,
  ) {
      withGivens(
          ts = cases.toList(),
          nameFn = nameFn,
      ) { case -> test(case.arg1) }
  }
  ```
  3–8 аргументов — тело с аргументами `test` столбцом:
  ```kotlin
  ) { case ->
      test(
          case.arg1,
          case.arg2,
          case.arg3,
      )
  }
  ```
  Тип `test` у 7–8 аргументов длиннее 120 символов — параметры лямбды-типа с новой строки:
  ```kotlin
      test: suspend BehaviorSpecGivenContainerScope.(
          arg1: A1,
          arg2: A2,
          arg3: A3,
          arg4: A4,
          arg5: A5,
          arg6: A6,
          arg7: A7,
      ) -> Unit,
  ```
  `GivenForbiddenExt.kt` — импорт `io.kotest.core.test.TestScope`; `private const val WITH_GIVENS_MESSAGE = "withGivens работает только в корне спеки"` (переносится из `GivenExt.kt:8`); 8 заглушек из `GivenExt.kt:109-163`:
  ```kotlin
  // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
  @Deprecated(WITH_GIVENS_MESSAGE, level = DeprecationLevel.ERROR)
  @Suppress("UnusedParameter")
  fun <A1> TestScope.withGivens(
      nameFn: (Case1<A1>) -> String,
      vararg cases: Case1<A1>,
      test: suspend TestScope.(arg1: A1) -> Unit,
  ): Unit = error(message = "unreachable")
  ```
  2–8 аргументов — так же, тип `test` у 7–8 — столбцом, как выше.
- [x] 4. Запустить `./gradlew :test --tests '*GivenExtSpec*'` — `BUILD SUCCESSFUL`, 2 теста.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/main`; файлы `GivenExt`, `GivenForbiddenExt` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «Заглушки withGivens в отдельном файле».

### Задача 3: `shouldThrow*Test` — по файлам получателя
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestExt.kt` — построители `throws*Test` и перегрузки `AbstractSpec`
- Создать: `src/main/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestContainerExt.kt` — перегрузки `ContainerScope`
- Создать: `src/main/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestForbiddenExt.kt` — заглушки

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — существующий `ShouldThrowTestExtSpec` (24 теста) и `grep` шага 5.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldThrowTestExtSpec*'` до правки — `BUILD SUCCESSFUL`, 24 теста.
- [x] 3. Минимальный код. `ShouldThrowTestExt.kt`:
  ```kotlin
  @PublishedApi
  internal inline fun <reified T : Throwable> throwsTest(
      options: TestOptions,
      noinline block: suspend TestScope.() -> Any?,
  ): TestDefinition =
      leafTest(options, { "throws ${T::class.simpleName}" }) { shouldThrow<T> { block() } }

  @PublishedApi
  internal inline fun <reified T : Throwable> throwsWithMessageTest(
      message: String,
      options: TestOptions,
      noinline block: suspend TestScope.() -> Any?,
  ): TestDefinition =
      leafTest(options, { "throws ${T::class.simpleName}: ${displayValue(message)}" }) {
          shouldThrowWithMessage<T>(message) { block() }
      }

  @PublishedApi
  internal inline fun <reified T : Throwable> throwsExactlyTest(
      options: TestOptions,
      noinline block: suspend TestScope.() -> Any?,
  ): TestDefinition =
      leafTest(options, { "throws exactly ${T::class.simpleName}" }) { shouldThrowExactly<T> { block() } }

  inline fun <reified T : Throwable> AbstractSpec.shouldThrowTest(
      options: TestOptions = TestOptions(),
      noinline block: suspend TestScope.() -> Any?,
  ) {
      add(throwsTest<T>(options, block))
  }

  inline fun <reified T : Throwable> AbstractSpec.shouldThrowWithMessageTest(
      message: String,
      options: TestOptions = TestOptions(),
      noinline block: suspend TestScope.() -> Any?,
  ) {
      add(
          throwsWithMessageTest<T>(
              message,
              options,
              block,
          ),
      )
  }

  inline fun <reified T : Throwable> AbstractSpec.shouldThrowExactlyTest(
      options: TestOptions = TestOptions(),
      noinline block: suspend TestScope.() -> Any?,
  ) {
      add(throwsExactlyTest<T>(options, block))
  }
  ```
  `ShouldThrowTestContainerExt.kt` — импорты `ContainerScope`, `TestScope`; три `suspend inline fun <reified T : Throwable> ContainerScope.shouldThrow…Test(…)` из `ShouldThrowTestExt.kt:57-77` с `registerTest(…)`, `throwsWithMessageTest` — аргументы столбцом, как выше.
  `ShouldThrowTestForbiddenExt.kt` — импорт `TestScope`; три заглушки из `ShouldThrowTestExt.kt:79-96`:
  ```kotlin
  // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
  @Deprecated(INSIDE_TEST_MESSAGE, level = DeprecationLevel.ERROR)
  @Suppress("UnusedParameter")
  fun <T : Throwable> TestScope.shouldThrowTest(
      options: TestOptions = TestOptions(),
      block: suspend TestScope.() -> Any?,
  ): Unit = error(message = "unreachable")
  ```
  `shouldThrowWithMessageTest`, `shouldThrowExactlyTest` — так же.
- [x] 4. Запустить `./gradlew :test --tests '*ShouldThrowTestExtSpec*'` — `BUILD SUCCESSFUL`, 24 теста.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/main`; файлы `ShouldThrowTestExt`, `ShouldThrowTestContainerExt`, `ShouldThrowTestForbiddenExt` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «shouldThrow*Test разнесён по файлам получателя».

### Задача 4: `Case`, `case`, `` `when` `` — согласованные подавления
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/Case.kt` — подавления, висячие запятые, перевод строки в конце
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/CaseExt.kt` — подавления, именованные аргументы, сигнатуры по KT-FMT-10
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/BehaviorSpecExt.kt` — подавление, именованные литералы

- [x] 1. Падающий тест: не применим — подавления и форма без поведения; проверка — существующие `GivenExtSpec` (`case` 1–8) и полный `:test` (`` `when` ``, `then`).
- [x] 2. Запустить `./gradlew :test` до правки — `BUILD SUCCESSFUL`.
- [x] 3. Минимальный код. `Case.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit

  data class Case1<A1>(
      val arg1: A1,
  )

  // Семейство по числу аргументов — в одном файле.
  @Suppress("OneClassPerFile")
  data class Case2<A1, A2>(
      val arg1: A1,
      val arg2: A2,
  )
  ```
  `Case3`…`Case8` — так же, с комментарием и `@Suppress("OneClassPerFile")`, все свойства с висячей запятой; файл кончается переводом строки.
  `CaseExt.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit

  fun <A1> case(arg1: A1): Case1<A1> {
      return Case1(arg1 = arg1)
  }

  fun <A1, A2> case(arg1: A1, arg2: A2): Case2<A1, A2> {
      return Case2(arg1 = arg1, arg2 = arg2)
  }

  fun <A1, A2, A3> case(
      arg1: A1,
      arg2: A2,
      arg3: A3,
  ): Case3<A1, A2, A3> {
      return Case3(
          arg1 = arg1,
          arg2 = arg2,
          arg3 = arg3,
      )
  }
  ```
  4–5 аргументов — так же; 6–8 — с подавлением:
  ```kotlin
  // Перегрузка по числу входов: каждый вход — отдельный параметр.
  @Suppress("LongParameterList")
  fun <A1, A2, A3, A4, A5, A6> case(
      arg1: A1,
      arg2: A2,
      arg3: A3,
      arg4: A4,
      arg5: A5,
      arg6: A6,
  ): Case6<A1, A2, A3, A4, A5, A6> {
      return Case6(
          arg1 = arg1,
          arg2 = arg2,
          arg3 = arg3,
          arg4 = arg4,
          arg5 = arg5,
          arg6 = arg6,
      )
  }
  ```
  `BehaviorSpecExt.kt` (имена `name` у `When`/`Then` сверены по Kotest 6.2.6):
  ```kotlin
  package io.github.nakulov.kotestkit

  import io.kotest.core.spec.style.scopes.BehaviorSpecGivenContainerScope
  import io.kotest.core.spec.style.scopes.BehaviorSpecWhenContainerScope
  import io.kotest.core.test.TestScope

  // Имя повторяет DSL Kotest.
  @Suppress("FunctionNaming")
  suspend fun BehaviorSpecGivenContainerScope.`when`(test: suspend BehaviorSpecWhenContainerScope.() -> Unit) {
      When(name = "call test class", test)
  }

  suspend fun BehaviorSpecWhenContainerScope.then(test: suspend TestScope.() -> Unit) {
      Then(name = "should verify result", test)
  }
  ```
- [x] 4. Запустить `./gradlew :test` — `BUILD SUCCESSFUL`.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/main`; файлы `Case`, `CaseExt`, `BehaviorSpecExt` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «Case, case и when — согласованные подавления».

### Задача 5: `TestReport` — стек через `StackWalker`
- Изменить: `src/main/kotlin/io/github/nakulov/kotestkit/TestReport.kt:7`, `:16-41` — `StackWalker`, именованные литералы, имена параметров лямбд

- [x] 1. Падающий тест: не применим — замена способа чтения стека без поведения (груминг 5/6: проверка — существующие тесты строки вызова и Kover).
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` до правки — `BUILD SUCCESSFUL`.
- [x] 3. Минимальный код:
  ```kotlin
  private val OBJECT_ADDRESS = Regex(pattern = """\b(?:[a-z_]\w*\.)+([A-Z][\w$]*)(?:/0x[0-9a-f]+)?@[0-9a-f]+\b""")

  /** Показ значения в имени теста: как у `print()` из Kotest, но без адресов объектов и не длиннее лимита. */
  @PublishedApi
  internal fun displayValue(value: Any?): String {
      val printed = printOrClassName(value)
      val shown = if (value is String) {
          printed
      } else {
          OBJECT_ADDRESS.replace(printed) { match -> shortClassName(match.groupValues[1]) }
      }
      return if (shown.length > MAX_VALUE_LENGTH) shown.take(MAX_VALUE_LENGTH) + "…" else shown
  }

  /** Ловит `Throwable`: циклический `toString` даёт `StackOverflowError`, а спека не должна терять все тесты. */
  private fun printOrClassName(value: Any?): String = try {
      value.print().value
  } catch (_: Throwable) {
      value?.let { nonNull -> nonNull::class.simpleName } ?: "<anonymous>"
  }

  private fun shortClassName(className: String): String {
      val lastPart = className.substringAfterLast(delimiter = '$')
      return when {
          "\$Lambda" in className -> "<lambda>"
          lastPart.isEmpty() || lastPart.first().isDigit() -> "<anonymous>"
          else -> lastPart
      }
  }

  /** Первый кадр вне библиотеки. Вызывать при регистрации, пока в стеке есть вызов из спеки. */
  internal fun callSite(): StackTraceElement =
      StackWalker.getInstance().walk { frames ->
          frames.filter { frame -> frame.className.substringBefore(delimiter = '$') !in LIBRARY_CLASSES }
              .findFirst()
              .get()
              .toStackTraceElement()
      }
  ```
- [x] 4. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/main`; файл `TestReport` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`, Kover 100%.
- [x] 6. Коммит — «Строка вызова ядра через StackWalker».

### Задача 6: бейзлайн main ядра удалён
- Удалить: `detekt-baseline-main.xml`

- [x] 1. Тест: не применим — файл бейзлайна; проверка — `check` без него.
- [x] 2. Запустить `grep -c '<ID>' detekt-baseline-main.xml` — `0`; не `0` — найти файл по ID и вернуться к его задаче.
- [x] 3. Удалить `detekt-baseline-main.xml`.
- [x] 4. Запустить `./gradlew :check` — `BUILD SUCCESSFUL`; ошибка «файл бейзлайна не найден» — ⚠️ и вопрос пользователю (банк требует удалять пустой бейзлайн).
- [x] 5. Проверки языка — не применимы.
- [x] 6. Коммит — «Бейзлайн main ядра удалён».

### Сверх плана: CI для PR в long-ветку
`.github/workflows/build.yml` — `pull_request.branches: [dev, 'long/**']`: правило репозитория требует `check` и для long-веток, а workflow запускался только для PR в `dev` — PR блока висел без проверки. Точечная правка в PR 1; общее исправление — задачей engineering-standards с раскаткой на все проекты.

### Приёмка
- [x] Публичный API ядра прежний: `./gradlew :test` зелёный без правки тестов; smoke зелёный («Технические детали»)
- [x] Крайние случаи: место вызова в корне и в контейнере ведёт к строке спеки (тесты места вызова `ShouldReturnTestExtSpec`)
- [x] `@Suppress` в PR — только из списка: `grep -rn '@Suppress' src/main` — заглушки, перегрузки, `Case2`…`Case8`, `` `when` ``
- [x] Полный набор тестов зелёный: `./gradlew check`

## PR 2: API serialization без находок detekt
**Объём:** `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/` — `JsonTestScope.kt`, `JsonTest.kt`, `CallSite.kt`, `WithJson.kt`, `DefaultTestJson.kt`; `serialization/detekt-baseline-main.xml` (удаляется); ≈ 6 файлов.

### Задача 7: `JsonTestScope` — подавления, именованные аргументы
- Изменить: `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/JsonTestScope.kt:31-65` — подавление класса, именованные аргументы, сигнатуры по KT-FMT-10
- Изменить: `JsonTestScope.kt:67-339` — подавления 68 заглушек, перенос параметров

- [x] 1. Падающий тест: не применим — подавления и форма без поведения; проверка — `JsonTestScopeSpec` (17 тестов) и `grep` шага 5.
- [x] 2. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` до правки — `BUILD SUCCESSFUL`, 17 тестов.
- [x] 3. Минимальный код. Класс и рабочие функции:
  ```kotlin
  /**
   * Приёмник блока [withJson]. Заглушки ниже — члены класса: член внутреннего приёмника перекрывает функции спеки,
   * поэтому другой способ создать тест внутри группы не компилируется.
   */
  // Заглушки — члены класса: только член приёмника перекрывает функции спеки, вынести их нельзя.
  @Suppress("TooManyFunctions", "LargeClass")
  class JsonTestScope internal constructor(
      @PublishedApi internal val spec: BehaviorSpecRootScope,
      @PublishedApi internal val json: Json,
  ) {

      /** Тест: ресурс -> DTO. Имя по умолчанию: `dto/user/full.json -> UserDto`. Сравнение через `shouldBe`. */
      inline fun <reified T : Any> shouldDecodeTest(
          resource: String,
          expected: T,
          options: TestOptions = TestOptions(),
      ) {
          decodeTest(
              spec = spec,
              json = json,
              resource = resource,
              expected = expected,
              typeName = T::class.simpleName,
              options = options,
          ) { json.serializersModule.serializer<T>() }
      }

      /** Тест: DTO -> ресурс. Имя по умолчанию: `UserDto -> dto/user/full.json`. Сравнение через `shouldEqualJson`. */
      inline fun <reified T : Any> shouldEncodeTest(
          value: T,
          resource: String,
          options: TestOptions = TestOptions(),
      ) {
          encodeTest(
              spec = spec,
              json = json,
              value = value,
              resource = resource,
              typeName = T::class.simpleName,
              options = options,
          ) { json.serializersModule.serializer<T>() }
      }

      /** KDoc без изменений — `JsonTestScope.kt:49-54`. */
      inline fun <reified T : Any> shouldRoundTripTest(resource: String, options: TestOptions = TestOptions()) {
          roundTripTest(
              spec = spec,
              json = json,
              resource = resource,
              typeName = T::class.simpleName,
              options = options,
              type = typeOf<T>(),
          )
      }

      /** KDoc без изменений — `JsonTestScope.kt:59-62`. */
      fun <T : Any> shouldRoundTripTest(
          resource: String,
          serializer: KSerializer<T>,
          options: TestOptions = TestOptions(),
      ) {
          roundTripTest(
              spec = spec,
              json = json,
              resource = resource,
              typeName = serializer.descriptor.serialName,
              options = options,
              serializer = serializer,
          )
      }
  ```
  Заглушки — каждая с комментарием и `@Suppress` после `@Deprecated`; параметры от трёх — столбцом (KT-FMT-10):
  ```kotlin
      // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
      @Deprecated(ONLY_JSON_TESTS, level = DeprecationLevel.ERROR)
      @Suppress("UnusedParameter")
      fun <Output> shouldReturnTest(
          expected: Output,
          options: TestOptions,
          block: suspend TestScope.() -> Output,
      ): Unit = throw UnsupportedOperationException(ONLY_JSON_TESTS)

      // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; перегрузка по числу входов.
      @Deprecated(ONLY_JSON_TESTS, level = DeprecationLevel.ERROR)
      @Suppress("UnusedParameter", "LongParameterList")
      fun <Output, Input1, Input2, Input3> shouldReturnTest(
          expected: Output,
          input1: Input1,
          input2: Input2,
          input3: Input3,
          options: TestOptions,
          block: suspend TestScope.(Input1, Input2, Input3) -> Output,
      ): Unit = throw UnsupportedOperationException(ONLY_JSON_TESTS)

      // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры; имя повторяет DSL Kotest.
      @Deprecated(ONLY_JSON_TESTS, level = DeprecationLevel.ERROR)
      @Suppress("UnusedParameter", "FunctionNaming")
      fun Given(name: String, test: suspend BehaviorSpecGivenContainerScope.() -> Unit): Unit =
          throw UnsupportedOperationException(ONLY_JSON_TESTS)

      // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
      // DEPRECATION: перекрывает устаревший add(RootTest) из Kotest.
      @Deprecated(ONLY_JSON_TESTS, level = DeprecationLevel.ERROR)
      @OptIn(KotestInternal::class)
      @Suppress("DEPRECATION", "UnusedParameter")
      fun add(test: RootTest): Unit = throw UnsupportedOperationException(ONLY_JSON_TESTS)
  ```
  - `LongParameterList` — у заглушек с 6+ параметрами (`shouldReturnTest` с 3+ входами и `options`, с 4+ входами без `options`);
  - `FunctionNaming` — у двух `Given` и двух `Context`;
  - остальные — `@Suppress("UnusedParameter")`.
  Перенос параметров 68 заглушек — автоисправлением (шаг «Detekt задачи»), затем сверка: у каждой заглушки комментарий и аннотация на месте, строки не длиннее 120.
- [x] 4. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` — `BUILD SUCCESSFUL`, 17 тестов.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/main`; файл `JsonTestScope` — `grep -c` → `0`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «JsonTestScope — согласованные подавления».

### Задача 8: `JsonTest` — подавления, именованные литералы
- Изменить: `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/JsonTest.kt:20-119`

- [x] 1. Падающий тест: не применим — подавления и форма без поведения; проверка — `JsonTestScopeSpec` (место вызова, отсутствующий ресурс, ведущий `/`).
- [x] 2. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` до правки — `BUILD SUCCESSFUL`.
- [x] 3. Минимальный код:
  ```kotlin
  // @PublishedApi: сигнатура встроена в код потребителя, сократить параметры — сломать собранные спеки.
  @Suppress("LongParameterList")
  @PublishedApi
  internal fun decodeTest(
      spec: BehaviorSpecRootScope,
      json: Json,
      resource: String,
      expected: Any,
      typeName: String?,
      options: TestOptions,
      serializer: () -> KSerializer<*>,
  ) {
      register(
          spec,
          options,
          defaultName = "$resource -> ${typeName ?: "<anonymous>"}",
      ) {
          json.decodeFromString(serializer(), readResource(resource)) shouldBe expected
      }
  }

  // @PublishedApi: сигнатура встроена в код потребителя, сократить параметры — сломать собранные спеки.
  // UNCHECKED_CAST: сериализатор приходит как KSerializer<*>, тип значения знает только вызывающий код.
  @Suppress("UNCHECKED_CAST", "LongParameterList")
  @PublishedApi
  internal fun encodeTest(
      spec: BehaviorSpecRootScope,
      json: Json,
      value: Any,
      resource: String,
      typeName: String?,
      options: TestOptions,
      serializer: () -> KSerializer<*>,
  ) {
      register(
          spec,
          options,
          defaultName = "${typeName ?: "<anonymous>"} -> $resource",
      ) {
          json.encodeToString(serializer() as KSerializer<Any>, value) shouldEqualJson readResource(resource)
      }
  }

  // @PublishedApi: сигнатура встроена в код потребителя, сократить параметры — сломать собранные спеки.
  @Suppress("LongParameterList")
  @PublishedApi
  internal fun roundTripTest(
      spec: BehaviorSpecRootScope,
      json: Json,
      resource: String,
      typeName: String?,
      options: TestOptions,
      type: KType,
  ) {
      // Сериализатор ищется в тесте: нет сериализатора у одного типа — падает его тест, а не вся спека.
      roundTripTest(
          spec = spec,
          json = json,
          resource = resource,
          typeName = typeName,
          options = options,
      ) { json.serializersModule.serializer(type) }
  }

  // @PublishedApi: сигнатура встроена в код потребителя, сократить параметры — сломать собранные спеки.
  @Suppress("LongParameterList")
  @PublishedApi
  internal fun roundTripTest(
      spec: BehaviorSpecRootScope,
      json: Json,
      resource: String,
      typeName: String,
      options: TestOptions,
      serializer: KSerializer<*>,
  ) {
      roundTripTest(
          spec = spec,
          json = json,
          resource = resource,
          typeName = typeName,
          options = options,
      ) { serializer }
  }

  // Общая часть двух @PublishedApi перегрузок: параметры приходят из их сигнатур как есть.
  // UNCHECKED_CAST: сериализатор приходит как KSerializer<*>, тип значения знает только вызывающий код.
  @Suppress("UNCHECKED_CAST", "LongParameterList")
  private fun roundTripTest(
      spec: BehaviorSpecRootScope,
      json: Json,
      resource: String,
      typeName: String?,
      options: TestOptions,
      serializer: () -> KSerializer<*>,
  ) {
      // Полная запись: значения по умолчанию и явные null образца есть и в ней. Остальное — как у рабочего Json.
      val writer = Json(from = json) {
          encodeDefaults = true
          explicitNulls = true
      }
      register(
          spec,
          options,
          defaultName = "$resource <-> ${typeName ?: "<anonymous>"}",
      ) {
          val source = readResource(resource)
          // Запись тем же сериализатором, что и разбор: у полиморфного корня иначе пропадёт дискриминатор.
          val rootSerializer = serializer() as KSerializer<Any>
          val written = writer.encodeToString(rootSerializer, json.decodeFromString(rootSerializer, source))
          written shouldEqualJson {
              fieldComparison = FieldComparison.Lenient
              numberFormat = NumberFormat.Lenient
              source
          }
      }
  }

  /** Ставит место вызова первым в стек: ошибки kotlinx и сравнения иначе не ведут к строке спеки. */
  @OptIn(KotestInternal::class)
  private fun register(
      spec: BehaviorSpecRootScope,
      options: TestOptions,
      defaultName: String,
      test: suspend TestScope.() -> Unit,
  ) {
      val site = callSite()
      val name = TestNameBuilder.builder(options.name ?: defaultName)
          .build()
      val definition = TestDefinitionBuilder.builder(name, TestType.Test)
          .withXmethod(TestXMethod.NONE)
          .withConfig(options.config)
          .build {
              try {
                  test()
              } catch (@Suppress("TooGenericExceptionCaught") failure: Throwable) {
                  // Ловим и AssertionError: место вызова — к любому падению теста, исключение летит дальше.
                  failure.stackTrace = arrayOf(site) + failure.stackTrace
                  throw failure
              }
          }
      spec.add(definition)
  }

  /** Ресурс classpath от корня `src/test/resources`; ведущий `/` допускается. */
  private fun readResource(path: String): String {
      val stream = Thread.currentThread()
          .contextClassLoader
          .getResourceAsStream(path.removePrefix(prefix = "/"))
          ?: throw AssertionError(/* detailMessage = */ "resource $path not found")
      return stream.use { input -> input.readBytes().decodeToString() }
  }
  ```
- [x] 4. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/main`; файл `JsonTest` — `grep -c` → `0`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «JsonTest — согласованные подавления».

### Задача 9: `CallSite` — `StackWalker`, именованные группы
- Изменить: `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/CallSite.kt:10-38`

- [x] 1. Падающий тест: не применим — замена способа чтения стека и разбора записи без поведения (груминг 5/6); проверка — тесты места вызова `JsonTestScopeSpec` («…первым в стеке место вызова») и Kover 100%.
- [x] 2. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` до правки — `BUILD SUCCESSFUL`.
- [x] 3. Минимальный код:
  ```kotlin
  /** `72#1:132,3` из раздела KotlinDebug: строки 132–134 класса — встроенный код вызова со строки 72. */
  private val KOTLIN_DEBUG_LINE = Regex(
      pattern = """(?<inputStart>\d+)#\d+(?:,(?<repeat>\d+))?:(?<outputStart>\d+)(?:,(?<increment>\d+))?""",
  )

  /** KDoc без изменений — `CallSite.kt:13-18`. */
  internal fun callSite(): StackTraceElement {
      val frame = StackWalker.getInstance().walk { frames ->
          frames.filter { stackFrame -> stackFrame.className.substringBefore(delimiter = '$') !in LIBRARY_CLASSES }
              .findFirst()
              .get()
              .toStackTraceElement()
      }
      val line = callerLine(frame) ?: return frame
      return StackTraceElement(
          frame.className,
          frame.methodName,
          frame.fileName,
          line,
      )
  }

  private fun callerLine(frame: StackTraceElement): Int? {
      val classPath = frame.className.replace(oldChar = '.', newChar = '/') + ".class"
      val classFile = Thread.currentThread()
          .contextClassLoader
          .getResourceAsStream(classPath) ?: return null
      val section = classFile.use { stream -> stream.readBytes().decodeToString() }
          .substringAfter(delimiter = "*S KotlinDebug", missingDelimiterValue = "")
          .substringAfter(delimiter = "*L\n")
          .substringBefore(delimiter = "*E")
      return section.lineSequence()
          .firstNotNullOfOrNull { entry -> KOTLIN_DEBUG_LINE.matchEntire(entry.trim())?.inputLine(frame.lineNumber) }
  }

  /** Строка исходника для строки класса [outputLine] по правилам JSR-45, `null`, если запись её не покрывает. */
  private fun MatchResult.inputLine(outputLine: Int): Int? {
      val inputStart = checkNotNull(numberOf(group = "inputStart"))
      val outputStart = checkNotNull(numberOf(group = "outputStart"))
      val repeat = numberOf(group = "repeat") ?: 1
      val step = numberOf(group = "increment") ?: 1
      val offset = outputLine - outputStart
      return if (offset in 0 until repeat * step) inputStart + offset / step else null
  }

  /** Число из именованной группы; `null` у необязательной группы без совпадения. */
  private fun MatchResult.numberOf(group: String): Int? = groups[group]?.value?.toInt()
  ```
- [x] 4. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/main`; файл `CallSite` — `grep -c` → `0`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`, Kover 100%.
- [x] 6. Коммит — «Строка вызова serialization через StackWalker».

### Задача 10: `WithJson`, `DefaultTestJson`
- Изменить: `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/WithJson.kt:15-21` — подавление заглушек
- Изменить: `serialization/src/main/kotlin/io/github/nakulov/kotestkit/serialization/DefaultTestJson.kt:7-11` — одиночные пробелы перед комментарием

- [x] 1. Падающий тест: не применим — подавление и пробелы без поведения; проверка — `WithJsonSpec` (3 теста).
- [x] 2. Запустить `./gradlew :serialization:test --tests '*WithJsonSpec*'` до правки — `BUILD SUCCESSFUL`.
- [x] 3. Минимальный код. `WithJson.kt`:
  ```kotlin
  // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
  @Deprecated(WITH_JSON_MESSAGE, level = DeprecationLevel.ERROR)
  @Suppress("UnusedParameter")
  fun ContainerScope.withJson(json: Json = DefaultTestJson, block: JsonTestScope.() -> Unit): Unit =
      throw UnsupportedOperationException(WITH_JSON_MESSAGE)

  // Заглушка @Deprecated(ERROR): параметры нужны только для сигнатуры.
  @Deprecated(WITH_JSON_MESSAGE, level = DeprecationLevel.ERROR)
  @Suppress("UnusedParameter")
  fun TestScope.withJson(json: Json = DefaultTestJson, block: JsonTestScope.() -> Unit): Unit =
      throw UnsupportedOperationException(WITH_JSON_MESSAGE)
  ```
  `DefaultTestJson.kt`:
  ```kotlin
  /** Json по умолчанию: каждый флаг — требование совместимости с сервером. */
  val DefaultTestJson: Json = Json {
      prettyPrint = true // читаемый JSON в отчёте о падении
      ignoreUnknownKeys = true // сервер добавил поле — старый DTO читается
      explicitNulls = false // сервер не прислал необязательное поле — null
      encodeDefaults = true // в запрос идут все поля, без надежды на значения по умолчанию сервера
      coerceInputValues = true // новое значение enum или null — значение по умолчанию поля
  }
  ```
- [x] 4. Запустить `./gradlew :serialization:test --tests '*WithJsonSpec*'` — `BUILD SUCCESSFUL`.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/main`; файлы `WithJson`, `DefaultTestJson` — `grep -c` → `0`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «WithJson и DefaultTestJson по стандарту».

### Задача 11: бейзлайн main serialization удалён
- Удалить: `serialization/detekt-baseline-main.xml`

- [x] 1. Тест: не применим — файл бейзлайна; проверка — `check` без него.
- [x] 2. Запустить `grep -c '<ID>' serialization/detekt-baseline-main.xml` — `0`.
- [x] 3. Удалить `serialization/detekt-baseline-main.xml`.
- [x] 4. Запустить `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 5. Проверки языка — не применимы.
- [x] 6. Коммит — «Бейзлайн main serialization удалён».

### Приёмка
- [x] API serialization прежний: `./gradlew :serialization:test` зелёный без правки тестов; smoke зелёный
- [x] Крайние случаи: место вызова при падении разбора, записи и round trip ведёт к строке спеки (`JsonTestScopeSpec`)
- [x] `@Suppress` — только из списка: `grep -rn '@Suppress' serialization/src/main`
- [x] Полный набор тестов зелёный: `./gradlew check`

## PR 3: спеки `shouldReturnTest` на `BehaviorSpec`
**Объём:** `src/test/kotlin/io/github/nakulov/kotestkit/` — `NextLine.kt`, `FirstFrame.kt`, `Color.kt`, `User.kt`, `Repo.kt`, `Holder.kt`, `ThrowingToString.kt`, `CyclicToString.kt`, `TestReportSpec.kt`, `ReturnTestSpec.kt`, `ShouldReturnTestContainerExtSpec.kt`, `ShouldReturnTestContainerExtSpecData.kt`, `ShouldReturnTestOptionsSpec.kt`, `ShouldReturnTestOptionsSpecData.kt`, `ShouldReturnTestExtSpec.kt`, `ShouldThrowTestExtSpec.kt` (только `nextLine`); `detekt-baseline-test.xml`; ≈ 17 файлов (разрешено сверх лимита: одна цель — спеки `shouldReturnTest`).

Распределение тестов `ShouldReturnTestExtSpec.kt` (по имени теста):

| Спека | Тесты |
|-------|-------|
| `TestReportSpec` (3) | «значения показываются без адресов объектов»; «значение длиннее 40 символов обрезается, кавычки считаются»; «вход с бросающим toString: спека не падает, в имени имя класса, следующий тест выполняется» |
| `ReturnTestSpec` (8) | «корень, 0–8 входов: имя по умолчанию показывает значения, порядок входов сохранён»; «TestOptions без имени оставляет имя по умолчанию»; «контейнер: имя по умолчанию показывает значения входов, null как <null>»; «корень и контейнер: разные значения в одном скоупе не дают номеров»; «полностью одинаковые вызовы сохраняют номер от Kotest»; «падение в корне, 0–8 входов: первый кадр стека — файл спеки и строка вызова»; «падение в контейнере, 0–8 входов: первый кадр стека — файл спеки и строка вызова»; «своя проверка и другое исключение в блоке: первой идёт настоящая строка в блоке» |
| `ShouldReturnTestContainerExtSpec` (9) | «контейнеры BehaviorSpec, 0–8 входов: каждый вызов создаёт один успешный конечный тест»; «контейнер, 0–8 входов: options.name заменяет имя»; «контейнер, 0–8 входов: тест падает при неверном ожидании»; «контейнер, 0 и 1 вход: testCase в блоке — сам тест, а не контейнер»; «контейнер: падение проверки не отменяет следующую»; «контейнер: enabled = false отключает тест»; «контейнер: blockingTest доходит до Kotest»; «контейнер любого стиля: вызов создаёт один успешный конечный тест»; «контейнер: явные типы и null в ожидании компилируются и работают» |
| `ShouldReturnTestOptionsSpec` (5) | «StringSpec, 0–8 входов: options.name и blockingTest доходят до Kotest, тест один и успешный»; «0–8 входов: coroutineTestScope доходит до Kotest как написан»; «все настройки options доходят до Kotest как написаны»; «enabled = false отключает тест»; «расширение из extensions вызывается» |
| `ShouldReturnTestExtSpec` (8) | «StringSpec, 0–8 входов без options: каждый вызов регистрирует один успешный тест»; «BehaviorSpec, 0 и 1 вход: каждый вызов регистрирует один успешный тест»; «0–8 входов: тест падает при неверном ожидании»; «один вход и лямбда без объявленных параметров: один тест, и он падает»; «BehaviorSpec: тест падает при неверном ожидании»; «withGivens: неверное ожидание роняет конечный тест, а не контейнер»; «матчер plusOrMinus как ожидание: верное значение проходит, неверное падает»; «явные типы и null в ожидании компилируются и работают» |

Итог: `TestReportSpec` 3, `ReturnTestSpec` 8, `ShouldReturnTestContainerExtSpec` 9, `ShouldReturnTestOptionsSpec` 5, `ShouldReturnTestExtSpec` 8 — 33. Каждая спека меньше 250 строк кода (`LargeClass`), кроме `ReturnTestSpec` (согласованное `@Suppress("LargeClass")`, «Обзор решения»); больше — ⚠️ и вопрос пользователю.

### Задача 12: помощники стека и значения для показа — по файлам
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/NextLine.kt`, `FirstFrame.kt` — помощники стека, исключение KT-TEST-6
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/Color.kt`, `User.kt`, `Repo.kt`, `Holder.kt`, `ThrowingToString.kt`, `CyclicToString.kt` — классы из конца `ShouldReturnTestExtSpec.kt`
- Изменить: `ShouldReturnTestExtSpec.kt`, `ShouldThrowTestExtSpec.kt` — закрытые `nextLine`, `firstFrame` и классы удалены

- [x] 1. Падающий тест: красная проверка — существующие тесты места вызова «падение в корне, 0–8 входов…», «падение в контейнере…», «своя проверка и другое исключение в блоке…» (`ShouldReturnTestExtSpec`), «брошен другой тип, блок в одну строку…», «блок бросил AssertionError…» (`ShouldThrowTestExtSpec`). Перенести `nextLine` как есть (индекс `[2]`):
  ```kotlin
  // NextLine.kt
  package io.github.nakulov.kotestkit

  // Исключение KT-TEST-6: ожидаемая строка вызова — номер строки спеки, литерал ломался бы от каждой правки файла.
  /** Номер строки, следующей за вызовом. Кадры: сама функция, вызвавшая лямбда. */
  internal fun nextLine(): Int = Throwable(/* message = */ "x").stackTrace[2].lineNumber + 1
  ```
  ```kotlin
  // FirstFrame.kt
  package io.github.nakulov.kotestkit

  import io.github.nakulov.kotestkit.testing.RanTest

  // Исключение KT-TEST-6: кадр стека Kotest переводится в сравнимый вид «файл:строка».
  internal fun RanTest.firstFrame(): String? =
      result.errorOrNull?.stackTrace?.first()?.let { frame -> "${frame.fileName}:${frame.lineNumber}" }
  ```
  Классы:
  ```kotlin
  // Color.kt
  package io.github.nakulov.kotestkit

  internal enum class Color {
      RED,
  }

  // User.kt
  package io.github.nakulov.kotestkit

  internal data class User(
      val id: Int,
  )

  // Repo.kt
  package io.github.nakulov.kotestkit

  internal class Repo

  // Holder.kt
  package io.github.nakulov.kotestkit

  internal data class Holder(
      val repo: Repo,
  )

  // ThrowingToString.kt
  package io.github.nakulov.kotestkit

  internal class ThrowingToString {

      override fun toString(): String = error(message = "x")
  }

  // CyclicToString.kt
  package io.github.nakulov.kotestkit

  internal class CyclicToString {

      override fun toString(): String = "$this"
  }
  ```
  В `ShouldReturnTestExtSpec.kt` `User(1)` → `User(id = 1)`, `Holder(Repo())` → `Holder(repo = Repo())` (KT-CLASS-8).
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*' --tests '*ShouldThrowTestExtSpec*'` — падает (предполагаю): тесты места вызова ждут `…Spec.kt:N`, получают другую строку — у `internal` функции из другого файла нет синтетического `access$nextLine`, кадр `[2]` — не лямбда спеки.
- [x] 3. Минимальный код: в `NextLine.kt` индекс `[1]` и KDoc «Кадры: сама функция, вызвавшая лямбда»:
  ```kotlin
  internal fun nextLine(): Int = Throwable(/* message = */ "x").stackTrace[1].lineNumber + 1
  ```
  Если на шаге 2 тесты зелёные — индекс `[2]` верен, шаг 3 отмечается «не понадобился» (⚠️ не нужен), KDoc описывает три кадра.
- [x] 4. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*' --tests '*ShouldThrowTestExtSpec*'` — `BUILD SUCCESSFUL`, 33 + 24.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `NextLine`, `FirstFrame`, `Color`, `User`, `Repo`, `Holder`, `ThrowingToString`, `CyclicToString` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «Помощники стека и значения для показа — по своим файлам».

### Задача 13: `TestReportSpec`
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/TestReportSpec.kt` — три теста `TestReportSpec` из таблицы; закрытая `fun same(value: Int): Int = value` переезжает сюда (её ссылка `::same` — проверяемое значение, не вызов чужой функции)
- Изменить: `ShouldReturnTestExtSpec.kt` — три теста и `same` удалены

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — число тестов (3 + 30) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` до переноса — 33 теста. — ✋ пропущен: 33 теста зафиксированы задачей 12; запуск после переноса показал 30 + 3.
- [x] 3. Минимальный код: три теста по шаблону «Технические детали» с «Исправлениями detekt в тестах»; тела проверок без изменения смысла.
- [x] 4. Запустить `./gradlew :test --tests '*TestReportSpec*' --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`, 3 + 30.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `TestReportSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «TestReportSpec на BehaviorSpec».

### Задача 14: `ReturnTestSpec`
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ReturnTestSpec.kt` — восемь тестов `ReturnTestSpec` из таблицы; `private const val SPEC_FILE = "ReturnTestSpec.kt"`
- Изменить: `ShouldReturnTestExtSpec.kt` — восемь тестов и `SPEC_FILE` удалены

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — число тестов (8 + 22) и зелёный запуск, тесты места вызова сверяют строки уже в новом файле.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` до переноса — 30 тестов. — ✋ пропущен: 30 тестов зафиксированы задачей 13; запуск после переноса показал 8 + 22.
- [x] 3. Минимальный код: перенос по шаблону; `throw IllegalStateException("x")` → `error(message = "x")` (`UseCheckOrError`); порядок строк «`lines += nextLine()` — проверяемый вызов» сохранить; литерал `"g"` в `childrenOf(listOf("g"))` — именованным аргументом (`NamedLiteralArgument`); над классом — согласованное подавление: строка-причина `// Восемь тестов с проверкой 0–8 входов: спека одного файла ReturnTest.kt, делить нельзя.` и `@Suppress("LargeClass")`.
- [x] 4. Запустить `./gradlew :test --tests '*ReturnTestSpec*' --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`, 8 + 22.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `ReturnTestSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ReturnTestSpec на BehaviorSpec».

### Задача 15: `ShouldReturnTestContainerExtSpec`
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestContainerExtSpec.kt` — девять тестов контейнера; закрытая `allForms` (регистрация 9 форм, не данные — остаётся функцией спеки)
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestContainerExtSpecData.kt` — имена по умолчанию литералом
- Изменить: `ShouldReturnTestExtSpec.kt` — девять тестов, `DEFAULT_NAMES`, `allForms` удалены

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — число тестов (9 + 13) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` до переноса — 22 теста.
- [x] 3. Минимальный код. `ShouldReturnTestContainerExtSpecData.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit

  fun makeDefaultNames(): List<String> {
      return listOf(
          "expected <empty string>",
          "\"1\" -> \"1\"",
          "(\"1\", \"2\") -> \"12\"",
          "(\"1\", \"2\", \"3\") -> \"123\"",
          "(\"1\", \"2\", \"3\", \"4\") -> \"1234\"",
          "(\"1\", \"2\", \"3\", \"4\", \"5\") -> \"12345\"",
          "(\"1\", \"2\", \"3\", \"4\", \"5\", \"6\") -> \"123456\"",
          "(\"1\", \"2\", \"3\", \"4\", \"5\", \"6\", \"7\") -> \"1234567\"",
          "(\"1\", \"2\", \"3\", \"4\", \"5\", \"6\", \"7\", \"8\") -> \"12345678\"",
      )
  }
  ```
  `DEFAULT_NAMES` → `makeDefaultNames()`. `allForms` — с именами аргументов:
  ```kotlin
  /** Все формы с 0–8 входами: конкатенация в ожидании заодно проверяет порядок входов. */
  private suspend fun ContainerScope.allForms(optionsFunction: (Int) -> TestOptions = { TestOptions() }) {
      shouldReturnTest(expected = "", options = optionsFunction(0)) { "" }
      shouldReturnTest(expected = "1", input = "1", options = optionsFunction(1)) { a -> a }
      shouldReturnTest(
          expected = "12",
          input1 = "1",
          input2 = "2",
          options = optionsFunction(2),
      ) { a, b -> a + b }
      // 3–8 входов — так же: expected = "123…", input1 = "1" … inputN = "N", options = optionsFunction(N), столбцом
  }
  ```
  Вызовы `allForms { TestOptions("$it") }` → `allForms { index -> TestOptions(name = "$index") }`. Тесты — по шаблону.
- [x] 4. Запустить `./gradlew :test --tests '*ShouldReturnTestContainerExtSpec*' --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`, 9 + 13.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `ShouldReturnTestContainerExtSpec`, `ShouldReturnTestContainerExtSpecData` — `grep -c` → `0`; `LargeClass` нет; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ShouldReturnTestContainerExtSpec на BehaviorSpec».

### Задача 16: `ShouldReturnTestOptionsSpec`
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestOptionsSpec.kt` — пять тестов опций
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestOptionsSpecData.kt` — опции вместо вложенной `fun options`
- Изменить: `ShouldReturnTestExtSpec.kt` — пять тестов удалены

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — число тестов (5 + 8) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` до переноса — 13 тестов.
- [x] 3. Минимальный код. `ShouldReturnTestOptionsSpecData.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit

  import io.kotest.core.test.config.TestConfig

  fun makeReturnTestOptions(name: String): TestOptions {
      return TestOptions(name = name, config = TestConfig(blockingTest = true))
  }
  ```
  Вложенная `fun options(name: String)` удаляется, вызовы `options("0")` → `makeReturnTestOptions(name = "0")`; `test.config!!` → `test.config.shouldNotBeNull()`; тесты — по шаблону.
- [x] 4. Запустить `./gradlew :test --tests '*ShouldReturnTestOptionsSpec*' --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`, 5 + 8.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `ShouldReturnTestOptionsSpec`, `ShouldReturnTestOptionsSpecData` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ShouldReturnTestOptionsSpec на BehaviorSpec».

### Задача 17: `ShouldReturnTestExtSpec` — корень
- Изменить: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldReturnTestExtSpec.kt` — оставшиеся 8 тестов на `BehaviorSpec`, импорты без неиспользуемых

- [x] 1. Падающий тест: не применим — перевод формы без поведения; проверка — число тестов (8) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` до перевода — 8 тестов. — ✋ пропущен: 8 тестов зафиксированы задачей 16; запуск после перевода показал 8.
- [x] 3. Минимальный код: восемь тестов `ShouldReturnTestExtSpec` из таблицы по шаблону; числа-ожидания — именованными аргументами, остальные — `const val` в `ShouldReturnTestExtSpecData.kt` (создать при первой такой константе; ➕ в объёме — сообщить).
- [x] 4. Запустить `./gradlew :test --tests '*ShouldReturnTestExtSpec*'` — `BUILD SUCCESSFUL`, 8.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `ShouldReturnTestExtSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ShouldReturnTestExtSpec на BehaviorSpec».

### Приёмка
- [x] Спеки `shouldReturnTest` на `BehaviorSpec`, каждая < 250 строк кода, кроме `ReturnTestSpec` (согласованное `@Suppress("LargeClass")`)
- [x] Число тестов 33 сохранено («Число тестов»)
- [x] Kover 100%, полный набор тестов зелёный: `./gradlew check`

## PR 4: спеки `shouldThrow*Test`, `withGivens`, `RunSpec` на `BehaviorSpec`
**Объём:** `src/test/kotlin/io/github/nakulov/kotestkit/` — `ShouldThrowTestExtSpec.kt`, `ShouldThrowTestOptionsSpec.kt`, `ShouldThrowTestOptionsSpecData.kt`, `ShouldThrowTestContainerExtSpec.kt`, `GivenExtSpec.kt`, `GivenExtSpecData.kt`, `testing/RunSpecSpec.kt`; `detekt-baseline-test.xml`; ≈ 8 файлов.

Распределение тестов `ShouldThrowTestExtSpec.kt` (по имени теста):

| Спека | Тесты |
|-------|-------|
| `ShouldThrowTestContainerExtSpec` (9) | «контейнеры BehaviorSpec: каждый вызов создаёт один успешный конечный тест»; «контейнер: options.name заменяет имя»; «контейнер: у каждого вызова своя проверка»; «контейнер: тест падает, если исключения нет»; «контейнер: падение проверки не отменяет следующую»; «контейнер: enabled = false отключает тест»; «контейнер: blockingTest доходит до Kotest»; «контейнер любого стиля: вызов создаёт один успешный конечный тест»; «контейнер: testCase в блоке — сам тест, а не контейнер» |
| `ShouldThrowTestOptionsSpec` (6) | «options.name и blockingTest доходят до Kotest, тест один и успешный»; «TestOptions без имени оставляет имя по умолчанию»; «coroutineTestScope доходит до Kotest как написан»; «все настройки options доходят до Kotest как написаны»; «enabled = false отключает тест»; «расширение из extensions вызывается» |
| `ShouldThrowTestExtSpec` (9) | «StringSpec, без options: каждый вызов регистрирует один успешный тест с именем по умолчанию»; «BehaviorSpec, без options: каждый вызов регистрирует один успешный тест»; «StringSpec: тест падает, если исключения нет»; «BehaviorSpec: тест падает, если исключения нет»; «withGivens: shouldThrowTest и shouldThrowWithMessageTest роняют конечные тесты, а не контейнер, когда блок не бросает»; «имя по умолчанию: сообщение показывается как значение и обрезается по лимиту»; «брошен другой тип, блок в одну строку: строка броска есть в cause»; «блок бросил AssertionError: настоящая строка в блоке идёт первой»; «корень: testCoroutineScheduler работает при coroutineTestScope = true» |

### Задача 18: `ShouldThrowTestContainerExtSpec`
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestContainerExtSpec.kt` — девять тестов контейнера
- Изменить: `ShouldThrowTestExtSpec.kt` — девять тестов удалены

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — число тестов (9 + 15) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldThrowTestExtSpec*'` до переноса — 24 теста.
- [x] 3. Минимальный код: перенос по шаблону с «Исправлениями detekt в тестах».
- [x] 4. Запустить `./gradlew :test --tests '*ShouldThrowTestContainerExtSpec*' --tests '*ShouldThrowTestExtSpec*'` — `BUILD SUCCESSFUL`, 9 + 15.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `ShouldThrowTestContainerExtSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ShouldThrowTestContainerExtSpec на BehaviorSpec».

### Задача 19: `ShouldThrowTestOptionsSpec`
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestOptionsSpec.kt` — шесть тестов опций
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestOptionsSpecData.kt`
- Изменить: `ShouldThrowTestExtSpec.kt` — шесть тестов удалены

- [x] 1. Падающий тест: не применим — перенос без поведения; проверка — число тестов (6 + 9) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldThrowTestExtSpec*'` до переноса — 15 тестов. — ✋ пропущен: 15 тестов зафиксированы задачей 18; запуск после переноса показал 6 + 9.
- [x] 3. Минимальный код. `ShouldThrowTestOptionsSpecData.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit

  import io.kotest.core.test.config.TestConfig

  fun makeThrowTestOptions(name: String): TestOptions {
      return TestOptions(name = name, config = TestConfig(blockingTest = true))
  }
  ```
  Вложенная `fun options` удаляется, `options("0")` → `makeThrowTestOptions(name = "0")`; `test.config!!` → `test.config.shouldNotBeNull()`; тесты — по шаблону.
- [x] 4. Запустить `./gradlew :test --tests '*ShouldThrowTestOptionsSpec*' --tests '*ShouldThrowTestExtSpec*'` — `BUILD SUCCESSFUL`, 6 + 9.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `ShouldThrowTestOptionsSpec`, `ShouldThrowTestOptionsSpecData` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ShouldThrowTestOptionsSpec на BehaviorSpec».

### Задача 20: `ShouldThrowTestExtSpec` — корень
- Изменить: `src/test/kotlin/io/github/nakulov/kotestkit/ShouldThrowTestExtSpec.kt` — оставшиеся 9 тестов на `BehaviorSpec`

- [x] 1. Падающий тест: не применим — перевод формы без поведения; проверка — число тестов (9) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*ShouldThrowTestExtSpec*'` до перевода — 9 тестов.
- [x] 3. Минимальный код: перевод по шаблону; `throw Exception("x")` в «брошен другой тип…» → `throw IllegalArgumentException(/* s = */ "x")` (не наследник `IllegalStateException` — смысл теста прежний).
- [x] 4. Запустить `./gradlew :test --tests '*ShouldThrowTestExtSpec*'` — `BUILD SUCCESSFUL`, 9.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `ShouldThrowTestExtSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «ShouldThrowTestExtSpec на BehaviorSpec».

### Задача 21: `GivenExtSpec`
- Изменить: `src/test/kotlin/io/github/nakulov/kotestkit/GivenExtSpec.kt` — на `BehaviorSpec`, ожидания из данных
- Создать: `src/test/kotlin/io/github/nakulov/kotestkit/GivenExtSpecData.kt` — ожидаемые аргументы и имена литералами (вместо `EXPECTED_NAMES`, `caseName`, `(1..8).map(Int::toString)`)

- [x] 1. Падающий тест: данные и спека:
  ```kotlin
  // GivenExtSpecData.kt
  package io.github.nakulov.kotestkit

  fun makeSeenArgs(): List<List<String>> {
      return makeSeenArgsOneToThree() + makeSeenArgsFourToFive() + makeSeenArgsSixToEight()
  }

  fun makeSeenArgsOneToThree(): List<List<String>> {
      return listOf(
          listOf(element = "1"),
          listOf(
              "1",
              "2",
          ),
          listOf(
              "1",
              "2",
              "3",
          ),
      )
  }

  fun makeSeenArgsFourToFive(): List<List<String>> {
      return listOf(
          listOf(
              "1",
              "2",
              "3",
              "4",
          ),
          listOf(
              "1",
              "2",
              "3",
              "4",
              "5",
          ),
      )
  }

  fun makeSeenArgsSixToEight(): List<List<String>> {
      return listOf(
          listOf(
              "1",
              "2",
              "3",
              "4",
              "5",
              "6",
          ),
          listOf(
              "1",
              "2",
              "3",
              "4",
              "5",
              "6",
              "7",
          ),
          listOf(
              "1",
              "2",
              "3",
              "4",
              "5",
              "6",
              "7",
              "8",
          ),
      )
  }

  fun makeCaseNames(): List<String> {
      return listOf(
          "Case1(arg1=1)",
          "Case1(arg1=p)",
          "Case2(arg1=1, arg2=2)",
          "Case2(arg1=p, arg2=q)",
          "Case3(arg1=1, arg2=2, arg3=3)",
          "Case3(arg1=p, arg2=q, arg3=r)",
          "Case4(arg1=1, arg2=2, arg3=3, arg4=4)",
          "Case4(arg1=p, arg2=q, arg3=r, arg4=s)",
          "Case5(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5)",
          "Case5(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t)",
          "Case6(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5, arg6=6)",
          "Case6(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t, arg6=u)",
          "Case7(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5, arg6=6, arg7=7)",
          "Case7(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t, arg6=u, arg7=v)",
          "Case8(arg1=1, arg2=2, arg3=3, arg4=4, arg5=5, arg6=6, arg7=7, arg8=8)",
          "Case8(arg1=p, arg2=q, arg3=r, arg4=s, arg5=t, arg6=u, arg7=v, arg8=w)",
      )
  }
  ```
  ```kotlin
  // GivenExtSpec.kt
  package io.github.nakulov.kotestkit

  import io.github.nakulov.kotestkit.testing.runBehaviorSpec
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe

  // Тесты 1–8 входов и заглушек: спека одного файла GivenExt.kt, делить нельзя.
  @Suppress("LargeClass")
  class GivenExtSpec : BehaviorSpec({
      given(name = "1–8 входов: все аргументы доходят до блока в своём порядке") {
          val seen = mutableListOf<List<String>>()
          `when` {
              runBehaviorSpec {
                  withGivens(nameFn = { case -> "$case" }, case(arg1 = "1")) { a ->
                      seen += listOf(a)
                  }
                  withGivens(nameFn = { case -> "$case" }, case(arg1 = "1", arg2 = "2")) { a, b ->
                      seen += listOf(a, b)
                  }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                      ),
                  ) { a, b, c ->
                      seen += listOf(
                          a,
                          b,
                          c,
                      )
                  }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                      ),
                  ) { a, b, c, d ->
                      seen += listOf(
                          a,
                          b,
                          c,
                          d,
                      )
                  }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                      ),
                  ) { a, b, c, d, e ->
                      seen += listOf(
                          a,
                          b,
                          c,
                          d,
                          e,
                      )
                  }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                          arg6 = "6",
                      ),
                  ) { a, b, c, d, e, f ->
                      seen += listOf(
                          a,
                          b,
                          c,
                          d,
                          e,
                          f,
                      )
                  }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                          arg6 = "6",
                          arg7 = "7",
                      ),
                  ) { a, b, c, d, e, f, g ->
                      seen += listOf(
                          a,
                          b,
                          c,
                          d,
                          e,
                          f,
                          g,
                      )
                  }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                          arg6 = "6",
                          arg7 = "7",
                          arg8 = "8",
                      ),
                  ) { a, b, c, d, e, f, g, h ->
                      seen += listOf(
                          a,
                          b,
                          c,
                          d,
                          e,
                          f,
                          g,
                          h,
                      )
                  }
              }
              then {
                  seen shouldBe makeSeenArgs()
              }
          }
      }

      given(name = "1–8 входов: на каждый случай один контейнер с именем из nameFn") {
          `when` {
              val run = runBehaviorSpec {
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(arg1 = "1"),
                      case(arg1 = "p"),
                  ) { _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(arg1 = "1", arg2 = "2"),
                      case(arg1 = "p", arg2 = "q"),
                  ) { _, _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                      ),
                      case(
                          arg1 = "p",
                          arg2 = "q",
                          arg3 = "r",
                      ),
                  ) { _, _, _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                      ),
                      case(
                          arg1 = "p",
                          arg2 = "q",
                          arg3 = "r",
                          arg4 = "s",
                      ),
                  ) { _, _, _, _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                      ),
                      case(
                          arg1 = "p",
                          arg2 = "q",
                          arg3 = "r",
                          arg4 = "s",
                          arg5 = "t",
                      ),
                  ) { _, _, _, _, _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                          arg6 = "6",
                      ),
                      case(
                          arg1 = "p",
                          arg2 = "q",
                          arg3 = "r",
                          arg4 = "s",
                          arg5 = "t",
                          arg6 = "u",
                      ),
                  ) { _, _, _, _, _, _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                          arg6 = "6",
                          arg7 = "7",
                      ),
                      case(
                          arg1 = "p",
                          arg2 = "q",
                          arg3 = "r",
                          arg4 = "s",
                          arg5 = "t",
                          arg6 = "u",
                          arg7 = "v",
                      ),
                  ) { _, _, _, _, _, _, _ -> }
                  withGivens(
                      nameFn = { case -> "$case" },
                      case(
                          arg1 = "1",
                          arg2 = "2",
                          arg3 = "3",
                          arg4 = "4",
                          arg5 = "5",
                          arg6 = "6",
                          arg7 = "7",
                          arg8 = "8",
                      ),
                      case(
                          arg1 = "p",
                          arg2 = "q",
                          arg3 = "r",
                          arg4 = "s",
                          arg5 = "t",
                          arg6 = "u",
                          arg7 = "v",
                          arg8 = "w",
                      ),
                  ) { _, _, _, _, _, _, _, _ -> }
              }
              then {
                  run.tests.map { test -> test.name } shouldBe makeCaseNames()
                  run.tests.map { test -> test.result.isSuccess } shouldBe List(size = 16) { true }
              }
          }
      }
  })
  ```
  `GivenExtSpec` больше 250 строк кода — согласованное `@Suppress("LargeClass")` («Обзор решения»).
- [x] 2. Запустить `./gradlew :test --tests '*GivenExtSpec*'` — падает только при расхождении литерала `makeCaseNames()` с выводом `Case…toString()`: расхождение — опечатка в литерале, сверить с текстом падения, не менять код.
- [x] 3. Минимальный код: код шага 1; старые `EXPECTED_NAMES`, `caseName` удалены.
- [x] 4. Запустить `./gradlew :test --tests '*GivenExtSpec*'` — `BUILD SUCCESSFUL`, 2.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `GivenExtSpec`, `GivenExtSpecData` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «GivenExtSpec на BehaviorSpec».

### Задача 22: `RunSpecSpec`
- Изменить: `src/test/kotlin/io/github/nakulov/kotestkit/testing/RunSpecSpec.kt`

- [x] 1. Падающий тест: не применим — перевод формы без поведения; проверка — число тестов (8) и зелёный запуск.
- [x] 2. Запустить `./gradlew :test --tests '*RunSpecSpec*'` до перевода — 8 тестов.
- [x] 3. Минимальный код:
  ```kotlin
  package io.github.nakulov.kotestkit.testing

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.core.test.TestType
  import io.kotest.engine.test.TestResult
  import io.kotest.matchers.collections.shouldBeEmpty
  import io.kotest.matchers.nulls.shouldBeNull
  import io.kotest.matchers.shouldBe
  import io.kotest.matchers.types.shouldBeInstanceOf

  class RunSpecSpec : BehaviorSpec({
      given(name = "спека без тестов даёт пустой отчёт без ошибки") {
          `when` {
              val run = runStringSpec { }
              then {
                  run.tests.shouldBeEmpty()
                  run.specError.shouldBeNull()
              }
          }
      }

      given(name = "успешный тест попадает в отчёт с именем") {
          `when` {
              val run = runStringSpec { "t" { } }
              then {
                  val test = run.tests.single()
                  test.name shouldBe "t"
                  test.path shouldBe listOf("t")
                  test.result.isSuccess shouldBe true
              }
          }
      }

      given(name = "упавший тест виден в отчёте и не роняет внешний") {
          `when` {
              val run = runStringSpec {
                  "t" { throw AssertionError(/* detailMessage = */ "boom") }
              }
              then {
                  val result = run.tests.single().result
                  result.isFailure shouldBe true
                  result.errorOrNull?.message shouldBe "boom"
              }
          }
      }

      given(name = "отключённый тест приходит как Ignored с настройками") {
          `when` {
              val run = runStringSpec {
                  "t".config(enabled = false) { }
              }
              then {
                  val test = run.tests.single()
                  test.result.shouldBeInstanceOf<TestResult.Ignored>()
                  test.config?.enabled shouldBe false
              }
          }
      }

      given(name = "дерево Given/When/Then: полные пути, родители остаются Success при упавшем Then") {
          `when` {
              val run = runBehaviorSpec {
                  given(name = "g") {
                      `when`(name = "w") {
                          then(name = "t") { throw AssertionError(/* detailMessage = */ "boom") }
                      }
                  }
              }
              then {
                  run.tests.map { test -> test.path } shouldBe listOf(
                      listOf("g", "w", "t"),
                      listOf("g", "w"),
                      listOf("g"),
                  )
                  run.tests.map { test -> test.result.isSuccess } shouldBe listOf(false, true, true)
              }
          }
      }

      given(name = "префикс и тип узла: у Given и Then свои, у теста StringSpec префикса нет") {
          `when` {
              val behavior = runBehaviorSpec {
                  given(name = "g") {
                      `when`(name = "w") {
                          then(name = "t") { }
                      }
                  }
              }
              val string = runStringSpec { "t" { } }
              then {
                  behavior.tests.map { test -> test.prefix } shouldBe listOf("Then: ", "When: ", "Given: ")
                  behavior.tests.map { test -> test.type } shouldBe listOf(
                      TestType.Test,
                      TestType.Container,
                      TestType.Container,
                  )
                  string.tests.single().prefix.shouldBeNull()
                  string.tests.single().type shouldBe TestType.Test
              }
          }
      }

      given(name = "отключённый тест: префикс и тип тоже в отчёте") {
          `when` {
              val run = runBehaviorSpec {
                  xgiven(name = "g") { }
              }
              then {
                  val test = run.tests.single()
                  test.prefix shouldBe "Given: "
                  test.type shouldBe TestType.Container
              }
          }
      }

      given(name = "исключение в теле спеки: тестов нет, ошибка в specError") {
          `when` {
              val run = runStringSpec { error(message = "boom") }
              then {
                  run.tests.shouldBeEmpty()
                  run.specError?.message shouldBe "boom"
              }
          }
      }
  })
  ```
- [x] 4. Запустить `./gradlew :test --tests '*RunSpecSpec*'` — `BUILD SUCCESSFUL`, 8.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `RunSpecSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «RunSpecSpec на BehaviorSpec».

### Приёмка
- [x] Спеки на `BehaviorSpec`, каждая < 250 строк кода, кроме `GivenExtSpec` (согласованное `@Suppress("LargeClass")`)
- [x] Число тестов 34 сохранено (24 + 2 + 8)
- [x] Полный набор тестов зелёный: `./gradlew check`

## PR 5: тесты serialization по стандарту
**Объём:** `serialization/src/test/kotlin/io/github/nakulov/kotestkit/serialization/` — `UserDto.kt`, `Profile.kt`, `Role.kt`, `SizeDto.kt`, `TagsDto.kt`, `Component.kt`, `Text.kt`, `UnknownComponent.kt`, `Point.kt`, `PointAsArray.kt`, `JsonTestScopeSpecData.kt`, `NextLine.kt`, `FirstFrame.kt`, `JsonTestScopeSpec.kt`, `WithJsonSpec.kt`; `serialization/detekt-baseline-test.xml` (удаляется); ≈ 16 файлов (разрешено сверх лимита: одна цель — тесты serialization).

### Задача 23: тестовые модели по файлам с `@SerialName`
- Создать: `UserDto.kt`, `Profile.kt`, `Role.kt`, `SizeDto.kt`, `TagsDto.kt`, `Component.kt`, `Text.kt`, `UnknownComponent.kt`, `Point.kt`, `PointAsArray.kt`
- Изменить: `JsonTestScopeSpecData.kt` — `makeComponentJson()`, `makeFullUser()`
- Изменить: `JsonTestScopeSpec.kt` — `ComponentJson` → `makeComponentJson()`, `ANYA` → `makeFullUser()`

- [x] 1. Падающий тест: не применим — перенос и аннотации без изменения формата (ключи `@SerialName` равны именам свойств); проверка — 20 тестов serialization. — ✋ вручную: не применим, проверка 20 тестами
- [x] 2. Запустить `./gradlew :serialization:test` до правки — `BUILD SUCCESSFUL`, 20.
- [x] 3. Минимальный код (каждый файл — `package io.github.nakulov.kotestkit.serialization` и свои импорты `SerialName`, `Serializable`):
  ```kotlin
  // UserDto.kt — nickname без `= null`: см. «Обзор решения», отступление от KT-CLASS-7
  @Serializable
  internal data class UserDto(
      @SerialName("id")
      val id: Int,
      @SerialName("name")
      val name: String,
      @SerialName("nickname")
      val nickname: String?,
      @SerialName("role")
      val role: Role = Role.USER,
      @SerialName("profile")
      val profile: Profile? = null,
  )

  // Profile.kt
  @Serializable
  internal data class Profile(
      @SerialName("city")
      val city: String,
  )

  // Role.kt
  @Serializable
  internal enum class Role {
      @SerialName("USER")
      USER,

      @SerialName("ADMIN")
      ADMIN,
  }

  // SizeDto.kt
  @Serializable
  internal data class SizeDto(
      @SerialName("width")
      val width: Float,
  )

  // TagsDto.kt
  @Serializable
  internal data class TagsDto(
      @SerialName("tags")
      val tags: Set<String>,
  )

  // Component.kt
  internal interface Component

  // Text.kt
  @Serializable
  @SerialName("Text")
  internal data class Text(
      @SerialName("text")
      val text: String,
      @SerialName("bold")
      val bold: Boolean = false,
  ) : Component

  // UnknownComponent.kt
  @Serializable
  @SerialName("Unknown")
  internal data object UnknownComponent : Component

  // Point.kt
  /** Класс без `@Serializable`: правило записи — только явный сериализатор. */
  internal data class Point(
      val x: Int,
      val y: Int,
  )

  // PointAsArray.kt
  import kotlinx.serialization.ExperimentalSerializationApi
  import kotlinx.serialization.KSerializer
  import kotlinx.serialization.builtins.ListSerializer
  import kotlinx.serialization.descriptors.SerialDescriptor
  import kotlinx.serialization.encoding.Decoder
  import kotlinx.serialization.encoding.Encoder
  import kotlinx.serialization.serializer

  /** `Point(1, 2)` <-> `[1, 2]`. */
  internal object PointAsArray : KSerializer<Point> {

      private val list = ListSerializer(serializer<Int>())

      @OptIn(ExperimentalSerializationApi::class)
      override val descriptor: SerialDescriptor = SerialDescriptor(serialName = "Point", original = list.descriptor)

      override fun serialize(encoder: Encoder, value: Point) {
          list.serialize(encoder, listOf(value.x, value.y))
      }

      override fun deserialize(decoder: Decoder): Point {
          val (x, y) = list.deserialize(decoder)
          return Point(x = x, y = y)
      }
  }
  ```
  `JsonTestScopeSpecData.kt`:
  ```kotlin
  package io.github.nakulov.kotestkit.serialization

  import kotlinx.serialization.json.Json
  import kotlinx.serialization.modules.SerializersModule
  import kotlinx.serialization.modules.polymorphic
  import kotlinx.serialization.modules.subclass
  import kotlinx.serialization.serializer

  /** Полиморфный корень через модуль; незнакомый `type` читается как [UnknownComponent]. */
  internal fun makeComponentJson(): Json {
      return Json(from = DefaultTestJson) {
          serializersModule = SerializersModule {
              polymorphic(Component::class) {
                  subclass(Text::class)
                  subclass(UnknownComponent::class)
                  defaultDeserializer { serializer<UnknownComponent>() }
              }
          }
      }
  }

  internal fun makeFullUser(): UserDto {
      return UserDto(
          id = 1,
          name = "Аня",
          nickname = "anya",
          role = Role.ADMIN,
          profile = Profile(city = "Москва"),
      )
  }
  ```
  В `JsonTestScopeSpec.kt`: `ComponentJson` → `makeComponentJson()`, `ANYA` → `makeFullUser()`, `private val ANYA` удалить.
- [x] 4. Запустить `./gradlew :serialization:test` — `BUILD SUCCESSFUL`, 20.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/test`; файлы моделей и `JsonTestScopeSpecData` — `grep -c` → `0`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «Тестовые модели serialization по файлам».

### Задача 24: `JsonTestScopeSpec`
- Изменить: `serialization/src/test/kotlin/io/github/nakulov/kotestkit/serialization/JsonTestScopeSpec.kt` — 17 тестов на `BehaviorSpec`
- Создать: `serialization/src/test/kotlin/io/github/nakulov/kotestkit/serialization/NextLine.kt`, `FirstFrame.kt` — из закрытых `nextLine`, `firstFrame` спеки, как в задаче 12 (пакет `io.github.nakulov.kotestkit.serialization`)

- [x] 1. Падающий тест: красная проверка — тесты места вызова `JsonTestScopeSpec` («…первым в стеке место вызова»); перенести `nextLine` в `NextLine.kt` с индексом `[2]`.
- [x] 2. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` — падает (предполагаю): тесты места вызова получают другую строку, как в задаче 12.
- [x] 3. Минимальный код: индекс `[1]` в `NextLine.kt` (зелёные на шаге 2 — оставить `[2]`); 17 тестов по шаблону с «Исправлениями detekt в тестах»; вызовы группы с именами: `shouldDecodeTest(resource = "…", expected = …)`, `shouldEncodeTest(value = …, resource = "…")`, `shouldRoundTripTest<T>(resource = "…")`, `shouldRoundTripTest(resource = "…", serializer = PointAsArray)`; `serializer<T>()` вместо `T.serializer()` (`ReifiedSerializer`).
- [x] 4. Запустить `./gradlew :serialization:test --tests '*JsonTestScopeSpec*'` — `BUILD SUCCESSFUL`, 17.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/test`; файлы `JsonTestScopeSpec`, `NextLine`, `FirstFrame` — `grep -c` → `0`; `LargeClass` у `JsonTestScopeSpec` подавлен согласованным `@Suppress("LargeClass")`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «JsonTestScopeSpec на BehaviorSpec».

### Задача 25: `WithJsonSpec`
- Изменить: `serialization/src/test/kotlin/io/github/nakulov/kotestkit/serialization/WithJsonSpec.kt`

- [x] 1. Падающий тест: не применим — перевод формы без поведения; проверка — число тестов (3) и зелёный запуск.
- [x] 2. Запустить `./gradlew :serialization:test --tests '*WithJsonSpec*'` до перевода — 3 теста.
- [x] 3. Минимальный код:
  ```kotlin
  package io.github.nakulov.kotestkit.serialization

  import io.github.nakulov.kotestkit.testing.runBehaviorSpec
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.shouldBe
  import io.kotest.matchers.string.shouldContain
  import kotlinx.serialization.json.Json

  class WithJsonSpec : BehaviorSpec({
      given(name = "withJson сам тест не создаёт: тесты группы регистрируются в корне спеки") {
          `when` {
              val run = runBehaviorSpec {
                  withJson { }
                  withJson {
                      shouldDecodeTest(
                          resource = "dto/user/new_server_fields.json",
                          expected = UserDto(id = 1, name = "Аня", nickname = null),
                      )
                  }
              }
              then {
                  run.tests.single().path shouldBe listOf("dto/user/new_server_fields.json -> UserDto")
              }
          }
      }

      given(name = "withJson(json): тесты группы используют переданный Json") {
          `when` {
              val run = runBehaviorSpec {
                  withJson(Json) {
                      shouldDecodeTest(
                          resource = "dto/user/new_server_fields.json",
                          expected = UserDto(id = 1, name = "Аня", nickname = null),
                      )
                  }
              }
              then {
                  run.tests.single().result.errorOrNull?.message shouldContain
                      "does not contain element with name 'OWNER' at path $.role"
              }
          }
      }

      given(name = "Json(DefaultTestJson) { ... } сохраняет флаги по умолчанию") {
          `when` {
              val run = runBehaviorSpec {
                  withJson(Json(DefaultTestJson) { }) {
                      shouldDecodeTest(
                          resource = "dto/user/new_server_fields.json",
                          expected = UserDto(id = 1, name = "Аня", nickname = null),
                      )
                  }
              }
              then {
                  run.tests.single().result.isSuccess shouldBe true
              }
          }
      }
  })
  ```
- [x] 4. Запустить `./gradlew :serialization:test --tests '*WithJsonSpec*'` — `BUILD SUCCESSFUL`, 3.
- [x] 5. Шаг «Detekt задачи», набор serialization `src/test`; файл `WithJsonSpec` — `grep -c` → `0`; `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «WithJsonSpec на BehaviorSpec».

### Задача 26: бейзлайн test serialization удалён
- Удалить: `serialization/detekt-baseline-test.xml`

- [x] 1. Тест: не применим — файл бейзлайна; проверка — `check` без него.
- [x] 2. Запустить `grep -c '<ID>' serialization/detekt-baseline-test.xml` — `0`.
- [x] 3. Удалить `serialization/detekt-baseline-test.xml`.
- [x] 4. Запустить `./gradlew :serialization:check` — `BUILD SUCCESSFUL`.
- [x] 5. Проверки языка — не применимы.
- [x] 6. Коммит — «Бейзлайн test serialization удалён».

### Приёмка
- [x] Тесты serialization на `BehaviorSpec`, модели по файлам с `@SerialName`; бейзлайнов serialization нет
- [x] Число тестов 20 сохранено, Kover 100%
- [x] Полный набор тестов зелёный: `./gradlew check`

## PR 6: примеры ядра в README по стандарту
**Объём:** `src/test/kotlin/io/github/nakulov/kotestkit/readme/` — `FirstTestExample.kt` (удалить), `Greeter.kt`, `GreeterSpec.kt`, `DependencyCallsExample.kt` (удалить), `Order.kt`, `OrderRepository.kt`, `OrderService.kt`, `OrderServiceSpec.kt`, `FragmentsExample.kt`, `TaxRates.kt`, `TaxCalculator.kt`, `TaskQueue.kt`, `Discount.kt`, `GetPricePerKilo.kt`, `ReadmeSyncSpec.kt`; `README.md`; `detekt-baseline-test.xml`; ≈ 17 файлов (разрешено сверх лимита: одна цель — примеры ядра).

### Задача 27: первый тест — `Greeter`, `GreeterSpec`
- Удалить: `readme/FirstTestExample.kt`
- Создать: `readme/Greeter.kt`, `readme/GreeterSpec.kt`
- Изменить: `README.md` — блок после «Первый тест, файл можно скопировать и запустить:» → два блока с подписями

- [x] 1. Падающий тест: правка README — абзац «Первый тест, файл можно скопировать и запустить:» и блок под ним заменяются на:
  ````markdown
  Первый тест — два файла, их можно скопировать и запустить. Класс:

  ```kotlin
  class Greeter {

      fun greet(name: String): String = "Привет, $name!"
  }
  ```

  Тест:

  ```kotlin
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.kotest.core.spec.style.BehaviorSpec

  class GreeterSpec : BehaviorSpec({
      val greeter = Greeter()

      shouldReturnTest(expected = "Привет, Аня!") { greeter.greet(name = "Аня") }
  })
  ```
  ````
- [x] 2. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*'` — падает: `shouldBeEmpty` перечисляет два новых блока.
- [x] 3. Минимальный код: `readme/Greeter.kt` — `package io.github.nakulov.kotestkit.readme` и блок «Класс»; `readme/GreeterSpec.kt` — `package io.github.nakulov.kotestkit.readme` и блок «Тест»; `FirstTestExample.kt` удалить.
- [x] 4. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*' --tests '*GreeterSpec*'` — `BUILD SUCCESSFUL`, 1 + 1.
- [x] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `Greeter`, `GreeterSpec` — `grep -c` → `0`; записей `FirstTestExample.kt` нет; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [x] 6. Коммит — «Первый тест README — файл на класс».

### Задача 28: вызовы зависимостей — `Order`, `OrderRepository`, `OrderService`, `OrderServiceSpec`
- Удалить: `readme/DependencyCallsExample.kt`
- Создать: `readme/Order.kt`, `readme/OrderRepository.kt`, `readme/OrderService.kt`, `readme/OrderServiceSpec.kt`
- Изменить: `README.md` — блок после «Вызовы зависимостей, целый файл:» → четыре блока с подписями

- [ ] 1. Падающий тест: правка README — абзац «Вызовы зависимостей, целый файл:» и блок под ним заменяются формой банка (KT-KIT-2):
  ````markdown
  Вызовы зависимостей — четыре файла. Модель:

  ```kotlin
  data class Order(
      val id: Long,
      val total: Int,
  )
  ```

  Репозиторий:

  ```kotlin
  interface OrderRepository {

      suspend fun save(order: Order)
  }
  ```

  Сервис:

  ```kotlin
  class OrderService(
      private val repository: OrderRepository,
  ) {

      suspend fun place(order: Order) {
          repository.save(order)
      }
  }
  ```

  Тест:

  ```kotlin
  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.mockk.coJustRun
  import io.mockk.coVerifySequence
  import io.mockk.mockk

  class OrderServiceSpec : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val repository = mockk<OrderRepository>()
      val service = OrderService(repository)

      given(name = "новый заказ") {
          val order = Order(id = 1000L, total = 20)
          coJustRun { repository.save(order) }
          `when` {
              service.place(order)
              then {
                  coVerifySequence { repository.save(order) }
              }
          }
      }
  })
  ```
  ````
- [ ] 2. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*'` — падает: четыре новых блока не найдены.
- [ ] 3. Минимальный код: четыре файла `readme/` — `package io.github.nakulov.kotestkit.readme` и свой блок; `DependencyCallsExample.kt` удалить.
- [ ] 4. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*' --tests '*OrderServiceSpec*'` — `BUILD SUCCESSFUL`, 1 + 1.
- [ ] 5. Шаг «Detekt задачи», набор ядро `src/test`; четыре файла — `grep -c` → `0`; записей `DependencyCallsExample.kt` нет; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [ ] 6. Коммит — «Вызовы зависимостей README — файл на класс».

### Задача 29: `FragmentsExample` и его классы
- Создать: `readme/TaxRates.kt`, `readme/TaxCalculator.kt`, `readme/TaskQueue.kt`, `readme/Discount.kt`, `readme/GetPricePerKilo.kt` — объявления из начала `FragmentsExample.kt`
- Изменить: `readme/FragmentsExample.kt` — именованные литералы, константы, имена параметров лямбд, `getPricePerKilo`
- Изменить: `README.md` — фрагменты раздела «Примеры» (блоки после подписей «Значение, с заглушкой мока:» … «Случай вне стандарта:», кроме «Вызовы зависимостей»)

- [ ] 1. Падающий тест: блоки README заменяются (по подписи перед блоком):
  «Значение, с заглушкой мока:»
  ```kotlin
  shouldReturnTest(expected = 20, options = TestOptions(name = "налог по ставке страны")) {
      every { rates.rateFor(country = "RU") } returns RU_TAX_RATE
      calculator.tax(price = 100, country = "RU")
  }
  ```
  «Состояние, которое можно вернуть из блока:»
  ```kotlin
  shouldReturnTest(expected = 1, options = TestOptions(name = "размер после добавления")) {
      queue.add(task)
      queue.size
  }
  ```
  «Значение со входом…»
  ```kotlin
  shouldReturnTest(expected = 90, input = 100) { price -> discount.apply(price) }
  ```
  «Настройки теста…»
  ```kotlin
  shouldReturnTest(
      expected = 180,
      options = TestOptions(name = "цена со скидкой", config = TestConfig(timeout = 1.seconds)),
  ) {
      discount.apply(price = 200)
  }
  ```
  «Исключение…»
  ```kotlin
  shouldThrowTest<RuntimeException> { Discount(percent = 150) }

  shouldThrowExactlyTest<IllegalArgumentException> { Discount(percent = 150) }

  shouldThrowWithMessageTest<IllegalArgumentException>(message = "Скидка должна быть от 0 до 100: 150") {
      Discount(percent = 150)
  }
  ```
  «Набор случаев:»
  ```kotlin
  withGivens(
      nameFn = { case -> "цена: ${case.arg2}" },
      case(arg1 = 270, arg2 = 300),
      case(arg1 = 360, arg2 = 400),
  ) { expected, price ->
      shouldReturnTest(expected) { discount.apply(price) }
  }
  ```
  «Общая подготовка:»
  ```kotlin
  given(name = "скидка 50%") {
      val half = Discount(percent = 50)
      shouldReturnTest(expected = 50) { half.apply(price = 100) }
      shouldReturnTest(expected = 0) { half.apply(price = 0) }
  }
  ```
  «Матчер: в наборе случаев имя даёт `nameFn`:»
  ```kotlin
  withGivens(
      nameFn = { case -> "цена: ${case.arg2}, вес: ${case.arg3}" },
      case(arg1 = 2.5, arg2 = 5.0, arg3 = 2.0),
  ) { expected, price, kilos ->
      shouldReturnTest(expected plusOrMinus PRICE_TOLERANCE) { getPricePerKilo(price, kilos) }
  }
  ```
  «Матчер в корне спеки: имя задаём сами:»
  ```kotlin
  shouldReturnTest(
      expected = PRICE_PER_KILO plusOrMinus ROUNDED_PRICE_TOLERANCE,
      options = TestOptions(name = "цена за килограмм"),
  ) {
      getPricePerKilo(price = 1.0, kilos = 3.0)
  }
  ```
  «Случай вне стандарта:»
  ```kotlin
  // Вне стандарта: один набор данных на разные given, см. #NN
  withContexts(first = 1, second = 2) { n ->
      given(name = "пустой кэш") {
          shouldReturnTest(n) { n }
      }
      given(name = "заполненный кэш") {
          shouldReturnTest(n) { n }
      }
  }
  ```
- [ ] 2. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*'` — падает: изменённые фрагменты не найдены.
- [ ] 3. Минимальный код. Объявления:
  ```kotlin
  // TaxRates.kt
  package io.github.nakulov.kotestkit.readme

  interface TaxRates {

      fun rateFor(country: String): Int
  }

  // TaxCalculator.kt
  package io.github.nakulov.kotestkit.readme

  private const val PERCENT = 100

  class TaxCalculator(
      private val rates: TaxRates,
  ) {

      fun tax(price: Int, country: String): Int = price * rates.rateFor(country) / PERCENT
  }

  // TaskQueue.kt
  package io.github.nakulov.kotestkit.readme

  class TaskQueue {

      val size: Int get() = tasks.size

      private val tasks = mutableListOf<String>()

      fun add(task: String) {
          tasks.add(task)
      }
  }

  // Discount.kt
  package io.github.nakulov.kotestkit.readme

  private const val MAX_PERCENT = 100

  class Discount(
      val percent: Int,
  ) {

      init {
          require(percent in 0..MAX_PERCENT) { "Скидка должна быть от 0 до 100: $percent" }
      }

      fun apply(price: Int): Int = price - price * percent / MAX_PERCENT
  }

  // GetPricePerKilo.kt
  package io.github.nakulov.kotestkit.readme

  fun getPricePerKilo(price: Double, kilos: Double): Double = price / kilos
  ```
  `FragmentsExample.kt` — константы над классом, тело — фрагменты шага 1 в том же порядке, каждый под своим комментарием из старого файла (`// значение, с заглушкой мока`, `// состояние, которое можно вернуть из блока`, `// значение, вход показан в имени теста`, `// настройки теста`, `// исключение`, `// набор случаев`, `// общая подготовка`, `// матчер: в наборе случаев имя даёт nameFn`, `// матчер в корне спеки: имя задаём сами`, `// случай вне стандарта`):
  ```kotlin
  package io.github.nakulov.kotestkit.readme

  import io.github.nakulov.kotestkit.TestOptions
  import io.github.nakulov.kotestkit.case
  import io.github.nakulov.kotestkit.shouldReturnTest
  import io.github.nakulov.kotestkit.shouldThrowExactlyTest
  import io.github.nakulov.kotestkit.shouldThrowTest
  import io.github.nakulov.kotestkit.shouldThrowWithMessageTest
  import io.github.nakulov.kotestkit.withGivens
  import io.kotest.core.spec.IsolationMode
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.core.test.config.TestConfig
  import io.kotest.datatest.withContexts
  import io.kotest.matchers.doubles.plusOrMinus
  import io.mockk.every
  import io.mockk.mockk
  import kotlin.time.Duration.Companion.seconds

  private const val RU_TAX_RATE = 20
  private const val PRICE_TOLERANCE = 1e-12
  private const val PRICE_PER_KILO = 0.333
  private const val ROUNDED_PRICE_TOLERANCE = 1e-3

  class FragmentsExample : BehaviorSpec({
      isolationMode = IsolationMode.InstancePerRoot

      val rates = mockk<TaxRates>()
      val calculator = TaxCalculator(rates)
      val queue = TaskQueue()
      val task = "отправить письмо"
      val discount = Discount(percent = 10)

      // значение, с заглушкой мока
      shouldReturnTest(expected = 20, options = TestOptions(name = "налог по ставке страны")) {
          every { rates.rateFor(country = "RU") } returns RU_TAX_RATE
          calculator.tax(price = 100, country = "RU")
      }

      // состояние, которое можно вернуть из блока
      shouldReturnTest(expected = 1, options = TestOptions(name = "размер после добавления")) {
          queue.add(task)
          queue.size
      }

      // значение, вход показан в имени теста
      shouldReturnTest(expected = 90, input = 100) { price -> discount.apply(price) }

      // настройки теста
      shouldReturnTest(
          expected = 180,
          options = TestOptions(name = "цена со скидкой", config = TestConfig(timeout = 1.seconds)),
      ) {
          discount.apply(price = 200)
      }

      // исключение
      shouldThrowTest<RuntimeException> { Discount(percent = 150) }

      shouldThrowExactlyTest<IllegalArgumentException> { Discount(percent = 150) }

      shouldThrowWithMessageTest<IllegalArgumentException>(message = "Скидка должна быть от 0 до 100: 150") {
          Discount(percent = 150)
      }

      // набор случаев
      withGivens(
          nameFn = { case -> "цена: ${case.arg2}" },
          case(arg1 = 270, arg2 = 300),
          case(arg1 = 360, arg2 = 400),
      ) { expected, price ->
          shouldReturnTest(expected) { discount.apply(price) }
      }

      // общая подготовка
      given(name = "скидка 50%") {
          val half = Discount(percent = 50)
          shouldReturnTest(expected = 50) { half.apply(price = 100) }
          shouldReturnTest(expected = 0) { half.apply(price = 0) }
      }

      // матчер: в наборе случаев имя даёт nameFn
      withGivens(
          nameFn = { case -> "цена: ${case.arg2}, вес: ${case.arg3}" },
          case(arg1 = 2.5, arg2 = 5.0, arg3 = 2.0),
      ) { expected, price, kilos ->
          shouldReturnTest(expected plusOrMinus PRICE_TOLERANCE) { getPricePerKilo(price, kilos) }
      }

      // матчер в корне спеки: имя задаём сами
      shouldReturnTest(
          expected = PRICE_PER_KILO plusOrMinus ROUNDED_PRICE_TOLERANCE,
          options = TestOptions(name = "цена за килограмм"),
      ) {
          getPricePerKilo(price = 1.0, kilos = 3.0)
      }

      // случай вне стандарта
      // Вне стандарта: один набор данных на разные given, см. #NN
      withContexts(first = 1, second = 2) { n ->
          given(name = "пустой кэш") {
              shouldReturnTest(n) { n }
          }
          given(name = "заполненный кэш") {
              shouldReturnTest(n) { n }
          }
      }
  })
  ```
- [ ] 4. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*' --tests '*FragmentsExample*'` — `BUILD SUCCESSFUL`, 1 + 17.
- [ ] 5. Шаг «Detekt задачи», набор ядро `src/test`; файлы `FragmentsExample`, `TaxRates`, `TaxCalculator`, `TaskQueue`, `Discount`, `GetPricePerKilo` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [ ] 6. Коммит — «Фрагменты README в форме банка».

### Задача 30: `ReadmeSyncSpec`
- Изменить: `src/test/kotlin/io/github/nakulov/kotestkit/readme/ReadmeSyncSpec.kt` — на `BehaviorSpec`, логика сверки прежняя

- [ ] 1. Падающий тест: не применим — перевод формы без поведения; проверка — 1 тест и зелёный запуск.
- [ ] 2. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*'` до перевода — 1 тест.
- [ ] 3. Минимальный код:
  ```kotlin
  package io.github.nakulov.kotestkit.readme

  import io.github.nakulov.kotestkit.then
  import io.github.nakulov.kotestkit.`when`
  import io.kotest.core.spec.style.BehaviorSpec
  import io.kotest.matchers.collections.shouldBeEmpty
  import io.kotest.matchers.collections.shouldNotBeEmpty
  import java.io.File

  class ReadmeSyncSpec : BehaviorSpec({
      given(name = "каждый пример из README есть в спеке") {
          `when` {
              val examples = File(/* pathname = */ "src/test/kotlin/io/github/nakulov/kotestkit/readme").walk()
                  .filter { file -> file.extension == "kt" && file.name != "ReadmeSyncSpec.kt" }
                  .joinToString(separator = "\n") { file -> normalize(file.readText()) }
              val blocks = Regex(pattern = "```kotlin\\n(.*?)```", option = RegexOption.DOT_MATCHES_ALL)
                  .findAll(File(/* pathname = */ "README.md").readText())
                  .map { match -> match.groupValues[1] }
                  .toList()
              then {
                  blocks.shouldNotBeEmpty()
                  blocks.filterNot { block -> normalize(block) in examples }
                      .shouldBeEmpty()
              }
          }
      }
  })

  // Исключение KT-TEST-6: текст README и файлов приводится к сравнимому виду — без отступов и крайних пустых строк.
  private fun normalize(text: String): String =
      "\n" + text.trim().lines().joinToString(separator = "\n") { line -> line.trim() } + "\n"
  ```
- [ ] 4. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*'` — `BUILD SUCCESSFUL`, 1.
- [ ] 5. Шаг «Detekt задачи», набор ядро `src/test`; файл `ReadmeSyncSpec` — `grep -c` → `0`; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [ ] 6. Коммит — «ReadmeSyncSpec на BehaviorSpec».

### Приёмка
- [ ] Блоки README ядра — по одному классу, `ReadmeSyncSpec` зелёный
- [ ] Число тестов 20 сохранено (`ReadmeSyncSpec` 1, `FragmentsExample` 17, `GreeterSpec` 1, `OrderServiceSpec` 1)
- [ ] Полный набор тестов зелёный: `./gradlew check`
- [ ] Документация: `README.md` — обновлён в задачах 27–29

## PR 7: примеры JSON в README по стандарту
**Объём:** `src/test/kotlin/io/github/nakulov/kotestkit/readme/` — `JsonExample.kt` (удалить), `UserDto.kt`, `UserDtoSpec.kt`, `UserSamplesSpec.kt`, `PaymentDto.kt`, `BigDecimalSerializer.kt`, `AppModule.kt`, `PaymentDtoSpec.kt`; `README.md`; `detekt-baseline-test.xml` (удаляется); ≈ 10 файлов.

### Задача 31: `JsonExample` — по файлам
- Удалить: `readme/JsonExample.kt`
- Создать: семь файлов `readme/` (ниже)
- Изменить: `README.md` — блоки раздела «JSON и DTO»: после «Целый файл, образцы лежат в `src/test/resources/dto/user/`:», после «`Json(DefaultTestJson) { ... }` сохраняет флаги по умолчанию:», в «Образец без ожидаемого значения»

- [ ] 1. Падающий тест: правка README (форма банка KT-KIT-10, KT-KIT-11, KT-KIT-12). Абзац «Целый файл, образцы лежат в `src/test/resources/dto/user/`:» и блок под ним:
  ````markdown
  Два файла, образцы лежат в `src/test/resources/dto/user/`. DTO:

  ```kotlin
  @Serializable
  data class UserDto(
      @SerialName("id")
      val id: Long,
      @SerialName("name")
      val name: String,
      @SerialName("nickname")
      val nickname: String? = null,
  )
  ```

  Тест:

  ```kotlin
  class UserDtoSpec : BehaviorSpec({
      withJson {
          shouldDecodeTest(
              resource = "dto/user/full.json",
              expected = UserDto(id = 1, name = "Аня", nickname = "anya"),
          )
          shouldDecodeTest(
              resource = "dto/user/without_nickname.json",
              expected = UserDto(id = 1, name = "Аня"),
          )
          shouldEncodeTest(
              value = UserDto(id = 1, name = "Аня", nickname = "anya"),
              resource = "dto/user/full.json",
          )
      }
  })
  ```
  ````
  Блок после «…сохраняет флаги по умолчанию:»:
  ```kotlin
  withJson(Json(DefaultTestJson) { serializersModule = appModule }) {
      shouldDecodeTest(
          resource = "dto/payment/card.json",
          expected = PaymentDto(id = 7, amount = "199.90".toBigDecimal()),
      )
      shouldEncodeTest(
          value = PaymentDto(id = 7, amount = "199.90".toBigDecimal()),
          resource = "dto/payment/card.json",
      )
  }
  ```
  Блок в «Образец без ожидаемого значения»:
  ```kotlin
  class UserSamplesSpec : BehaviorSpec({
      withJson {
          shouldRoundTripTest<UserDto>(resource = "dto/user/full.json")
          shouldRoundTripTest<UserDto>(resource = "dto/user/without_nickname.json")
      }
  })
  ```
- [ ] 2. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*'` — падает: новые блоки JSON не найдены.
- [ ] 3. Минимальный код (`package io.github.nakulov.kotestkit.readme` в каждом файле):
  - `UserDto.kt` — импорты `kotlinx.serialization.SerialName`, `kotlinx.serialization.Serializable`; блок «DTO» шага 1;
  - `UserDtoSpec.kt` — импорты `io.github.nakulov.kotestkit.serialization.withJson`, `io.kotest.core.spec.style.BehaviorSpec`; блок «Тест»;
  - `UserSamplesSpec.kt` — те же импорты; блок «Образец без ожидаемого значения»;
  - `PaymentDto.kt`:
    ```kotlin
    import java.math.BigDecimal
    import kotlinx.serialization.Contextual
    import kotlinx.serialization.SerialName
    import kotlinx.serialization.Serializable

    @Serializable
    data class PaymentDto(
        @SerialName("id")
        val id: Long,
        @SerialName("amount")
        @Contextual
        val amount: BigDecimal,
    )
    ```
  - `BigDecimalSerializer.kt`:
    ```kotlin
    import java.math.BigDecimal
    import kotlinx.serialization.KSerializer
    import kotlinx.serialization.descriptors.PrimitiveKind
    import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
    import kotlinx.serialization.descriptors.SerialDescriptor
    import kotlinx.serialization.encoding.Decoder
    import kotlinx.serialization.encoding.Encoder

    object BigDecimalSerializer : KSerializer<BigDecimal> {

        override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(
            serialName = "BigDecimal",
            kind = PrimitiveKind.STRING,
        )

        override fun serialize(encoder: Encoder, value: BigDecimal) {
            encoder.encodeString(value.toPlainString())
        }

        override fun deserialize(decoder: Decoder): BigDecimal {
            return BigDecimal(decoder.decodeString())
        }
    }
    ```
  - `AppModule.kt`:
    ```kotlin
    import java.math.BigDecimal
    import kotlinx.serialization.modules.SerializersModule

    val appModule: SerializersModule = SerializersModule { contextual(BigDecimal::class, BigDecimalSerializer) }
    ```
  - `PaymentDtoSpec.kt` — импорты `io.github.nakulov.kotestkit.serialization.DefaultTestJson`, `io.github.nakulov.kotestkit.serialization.withJson`, `io.kotest.core.spec.style.BehaviorSpec`, `kotlinx.serialization.json.Json`:
    ```kotlin
    class PaymentDtoSpec : BehaviorSpec({
        withJson(Json(DefaultTestJson) { serializersModule = appModule }) {
            shouldDecodeTest(
                resource = "dto/payment/card.json",
                expected = PaymentDto(id = 7, amount = "199.90".toBigDecimal()),
            )
            shouldEncodeTest(
                value = PaymentDto(id = 7, amount = "199.90".toBigDecimal()),
                resource = "dto/payment/card.json",
            )
        }
    })
    ```
  `JsonExample.kt` удалить.
- [ ] 4. Запустить `./gradlew :test --tests '*ReadmeSyncSpec*' --tests '*UserDtoSpec*' --tests '*UserSamplesSpec*' --tests '*PaymentDtoSpec*'` — `BUILD SUCCESSFUL`, 1 + 3 + 2 + 2.
- [ ] 5. Шаг «Detekt задачи», набор ядро `src/test`; семь файлов — `grep -c` → `0`; записей `JsonExample.kt` нет; `./gradlew :check` — `BUILD SUCCESSFUL`.
- [ ] 6. Коммит — «Примеры JSON в README — файл на класс».

### Задача 32: бейзлайн test ядра удалён
- Удалить: `detekt-baseline-test.xml`

- [ ] 1. Тест: не применим — файл бейзлайна; проверка — `check` без него.
- [ ] 2. Запустить `grep -c '<ID>' detekt-baseline-test.xml` — `0`; не `0` — найти файл по ID и вернуться к его задаче.
- [ ] 3. Удалить `detekt-baseline-test.xml`.
- [ ] 4. Запустить `./gradlew check` — `BUILD SUCCESSFUL` в обоих модулях.
- [ ] 5. Запустить `grep -rn '@Suppress' src serialization/src` — только места из списка «Обзор решения».
- [ ] 6. Коммит — «Бейзлайн test ядра удалён».

### Приёмка
- [ ] Блоки JSON в README — по одному классу, в форме банка; `ReadmeSyncSpec` зелёный
- [ ] Число тестов 7 сохранено (`UserDtoSpec` 3, `UserSamplesSpec` 2, `PaymentDtoSpec` 2)
- [ ] Документация: `README.md` — обновлён в задаче 31
- [ ] Последний блок: критерии цели из «Обзора» — по пунктам:
  - [ ] `./gradlew check` зелёный; `ls detekt-baseline-*.xml serialization/detekt-baseline-*.xml` — файлов нет
  - [ ] число тестов 114 (ядро 94, serialization 20)
  - [ ] Kover 100% в обоих модулях
  - [ ] `ReadmeSyncSpec` зелёный; smoke зелёный
  - [ ] каждый `@Suppress` — из согласованного списка

## Открыто
- нет

## После завершения
- Ручная проверка: в IDE открыть `ShouldReturnTestExt.kt` и `JsonTestScope.kt` — подсказка detekt не показывает находок; вызов `shouldReturnTest` внутри `then { }` подсвечен ошибкой «Нельзя вызывать внутри теста…».
- Выпуск: в release notes следующей версии — разнесённые фасады `…Kt`, потребителю нужна пересборка.
