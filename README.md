# KotestKit

Обёртки над Kotest: тест одним вызовом, параметризованные случаи через `withGivens`, тесты соответствия JSON и DTO
на kotlinx.serialization и единый стандарт формы unit-тестов.

## Подключение

Требования: JVM 17, Kotlin не ниже 2.3. Kotest 6.2.6 приходит транзитивно, отдельно его подключать не нужно.

`settings.gradle.kts`. `mavenCentral()` нужен, иначе не найдётся Kotest:

```kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()

        maven {
            url = uri("https://maven.pkg.github.com/Nakulov/KotestKit")
            credentials {
                username = providers.gradleProperty("gpr.user").get()
                password = providers.gradleProperty("gpr.key").get()
            }
        }
    }
}
```

`~/.gradle/gradle.properties`. Нужен токен classic с `read:packages`, без него GitHub Packages не отдаёт и публичный
пакет:

```properties
gpr.user=<логин GitHub>
gpr.key=<токен>
```

`build.gradle.kts`. `mockk` подключается отдельно, он нужен для третьей формы тестов:

```kts
dependencies {
    testImplementation("io.github.nakulov:kotestkit:2.3.0")
    testImplementation("io.mockk:mockk:1.14.9")
}

tasks.test {
    useJUnitPlatform()
}
```

Тесты JSON — отдельный артефакт `kotestkit-serialization`, проекту без JSON он не нужен. kotlinx.serialization он не
приносит: `kotlinx-serialization-json` подключает сам проект, не ниже 1.9.0. `kotlinx-serialization-core` приходит с
Kotest (сейчас 1.9.0). Плагин serialization нужен для `@Serializable` в DTO:

```kts
plugins {
    kotlin("plugin.serialization") version "<версия Kotlin проекта>"
}

dependencies {
    testImplementation("io.github.nakulov:kotestkit-serialization:2.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
}
```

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

Устройство самого Kotest описано в [его документации](https://kotest.io/docs/framework/framework.html).

## Как писать тесты

Стандарт описывает форму unit-тестов: как писать, а не что покрывать. Стиль спек — `BehaviorSpec`. Стандарт действует
для проектов-потребителей. Собственные спеки библиотеки пишутся по [банку знаний стандарта](https://github.com/Nakulov/engineering-standards/blob/dev/docs/testing/kotlin/README.md).

Форма выбирается по тому, что проверяет тест, а не по типу класса:

| Что проверяет тест | Форма |
|---|---|
| Значение, в том числе состояние, которое можно вернуть из блока | `shouldReturnTest` |
| Только брошенное исключение | `shouldThrow*Test` |
| Вызовы зависимостей, возможно вместе со значением или исключением | `given`/`when`/`then` с `verifySequence` или `coVerifySequence` |
| Соответствие JSON и DTO | `shouldDecodeTest` / `shouldEncodeTest` внутри `withJson` |
| Образец JSON без ожидаемого DTO | `shouldRoundTripTest` внутри `withJson` |

### Правила

1. В третьей форме 1 given = 1 when = 1 then. Случай `withGivens` считается за один `given`, внутри него допустимы `when` и `then`.
2. `shouldReturnTest` и `shouldThrow*Test` — самостоятельные тесты, основная форма в корне спеки.
3. Контейнер вокруг них нужен только для набора случаев (`withGivens`) или общей подготовки (`given`). В `given` с общей подготовкой их может быть несколько.
4. Параметризованные тесты пишутся только через `withGivens`.
5. Спека с моками ставит `isolationMode = IsolationMode.InstancePerRoot`. Ручного сброса через `clearMocks` и `beforeTest` нет.
6. Неточные значения проверяются матчером. Внутри контейнера случай описывает имя контейнера, отдельное имя тесту не нужно. В корне спеки или когда таких тестов в контейнере несколько, имя задаётся через `options`: иначе тест называется `expected ToleranceMatcher`.
7. Случай вне стандарта пишется прямым вызовом Kotest и фиксируется комментарием `// Вне стандарта: <причина>` прямо над тестом. Если нужно решение в библиотеке, заводится задача в KotestKit, её номер указывается в комментарии. Ассистент сначала сообщает о таком случае владельцу.

### Примеры

Значение, с заглушкой мока:

```kotlin
shouldReturnTest(expected = 20, options = TestOptions(name = "налог по ставке страны")) {
    every { rates.rateFor(country = "RU") } returns RU_TAX_RATE
    calculator.tax(price = 100, country = "RU")
}
```

Состояние, которое можно вернуть из блока:

```kotlin
shouldReturnTest(expected = 1, options = TestOptions(name = "размер после добавления")) {
    queue.add(task)
    queue.size
}
```

Значение со входом. Вход передаётся в блок и попадает в имя теста, здесь `100 -> 90`:

```kotlin
shouldReturnTest(expected = 90, input = 100) { price -> discount.apply(price) }
```

Настройки теста. `TestOptions` задаёт имя и `TestConfig` из Kotest:

```kotlin
shouldReturnTest(
    expected = 180,
    options = TestOptions(name = "цена со скидкой", config = TestConfig(timeout = 1.seconds)),
) {
    discount.apply(price = 200)
}
```

Исключение. `shouldThrowTest` принимает и наследников указанного типа, `shouldThrowExactlyTest` только сам тип,
`shouldThrowWithMessageTest` дополнительно сверяет сообщение:

```kotlin
shouldThrowTest<RuntimeException> { Discount(percent = 150) }

shouldThrowExactlyTest<IllegalArgumentException> { Discount(percent = 150) }

shouldThrowWithMessageTest<IllegalArgumentException>(message = "Скидка должна быть от 0 до 100: 150") {
    Discount(percent = 150)
}
```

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

Набор случаев:

```kotlin
withGivens(
    nameFn = { case -> "цена: ${case.arg2}" },
    case(arg1 = 270, arg2 = 300),
    case(arg1 = 360, arg2 = 400),
) { expected, price ->
    shouldReturnTest(expected) { discount.apply(price) }
}
```

Общая подготовка:

```kotlin
given(name = "скидка 50%") {
    val half = Discount(percent = 50)
    shouldReturnTest(expected = 50) { half.apply(price = 100) }
    shouldReturnTest(expected = 0) { half.apply(price = 0) }
}
```

Матчер: в наборе случаев имя даёт `nameFn`:

```kotlin
withGivens(
    nameFn = { case -> "цена: ${case.arg2}, вес: ${case.arg3}" },
    case(arg1 = 2.5, arg2 = 5.0, arg3 = 2.0),
) { expected, price, kilos ->
    shouldReturnTest(expected plusOrMinus PRICE_TOLERANCE) { getPricePerKilo(price, kilos) }
}
```

Матчер в корне спеки: имя задаём сами:

```kotlin
shouldReturnTest(
    expected = PRICE_PER_KILO plusOrMinus ROUNDED_PRICE_TOLERANCE,
    options = TestOptions(name = "цена за килограмм"),
) {
    getPricePerKilo(price = 1.0, kilos = 3.0)
}
```

Случай вне стандарта:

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

### JSON и DTO

Тест ловит расхождение DTO с форматом сервера до запуска приложения: образец ответа → ожидаемый DTO и обратно.
Образцы — ресурсы `.json` в `src/test/resources`, путь задаётся от этого корня. `shouldDecodeTest` разбирает образец и
сравнивает с DTO через `shouldBe`, при несовпадении Kotest называет поле. `shouldEncodeTest` кодирует DTO и сравнивает
с образцом через `shouldEqualJson`: порядок ключей и пробелы не важны, отчёт называет путь поля. Имя теста — путь
образца и тип, например `dto/user/full.json -> UserDto`. Своё имя и `TestConfig` задаются через `options`, как у
`shouldReturnTest`.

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

По умолчанию `withJson` берёт `DefaultTestJson`. Его флаги — требования к `Json` приложения: старый DTO читает ответ
нового сервера.

| Флаг | Зачем |
|---|---|
| `ignoreUnknownKeys = true` | Сервер добавил поле — старый DTO читается |
| `explicitNulls = false` | Сервер не прислал необязательное поле — `null` |
| `coerceInputValues = true` | Новое значение enum или `null` — значение поля по умолчанию |
| `encodeDefaults = true` | В запрос идут все поля, без надежды на значения по умолчанию сервера |
| `prettyPrint = true` | Читаемый JSON в отчёте о падении, на сравнение не влияет |

Если у `Json` приложения другие флаги или нужен `SerializersModule` (для `@Contextual` и полиморфизма), передайте свой
экземпляр. `Json(DefaultTestJson) { ... }` сохраняет флаги по умолчанию:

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

#### Образец без ожидаемого значения

Когда образцов много, а ожидаемых DTO нет (модели генерируются, тесты пишет генератор), эталоном служит сам образец.
`shouldRoundTripTest<T>(resource)` разбирает образец `Json` группы, записывает результат полностью (копией этого `Json`
с `encodeDefaults = true` и `explicitNulls = true`) и проверяет, что образец — подмножество записи. Значения по
умолчанию и явные `null` в образце не дают ложного падения, лишние ключи записи допускаются, `1` и `1.0` равны. Если
разбор потерял поле, отчёт называет путь: `At 'vertical.gap' expected 's' but was 'zero'`. Имя теста — путь образца и
тип, например `dto/user/full.json <-> UserDto`.

```kotlin
class UserSamplesSpec : BehaviorSpec({
    withJson {
        shouldRoundTripTest<UserDto>(resource = "dto/user/full.json")
        shouldRoundTripTest<UserDto>(resource = "dto/user/without_nickname.json")
    }
})
```

Полиморфный корень берёт сериализатор из `serializersModule` группы: `shouldRoundTripTest<Component>(...)`. Если
`serializer<T>()` не даёт нужного правила (`@file:UseSerializers`, `@Contextual` у корня), передайте сериализатор явно:
`shouldRoundTripTest("samples/event/click.json", EventSerializer)`, имя теста тогда заканчивается `serialName`.

Граница проверки: если значение в образце равно значению по умолчанию, потерю этого поля при разборе тест не заметит.
Её ловят образцы со значением не по умолчанию.

## Ограничения

- `shouldReturnTest` принимает до 8 входов, `expected` не считается. `case` у `withGivens` принимает до 8 аргументов,
  `expected` считается, если передаётся через `case`.
- `withGivens` работает только в корне `BehaviorSpec`.
- `withJson` работает только в корне `BehaviorSpec`. Внутри него тесты создают только `shouldDecodeTest`,
  `shouldEncodeTest` и `shouldRoundTripTest`, другие вызовы — ошибка компиляции. `withJson` сам тест не создаёт: тесты группы лежат в корне
  спеки.
- Образцы JSON только в ресурсах, строки с JSON в коде не поддерживаются.
- Вызов внутри теста — ошибка компиляции, в том числе `then` внутри `then`.
- Типы `expected` и результата блока при компиляции не сверяются: `Output` выводится как общий супертип, поэтому
  `shouldReturnTest(1) { "x" }` компилируется и падает при запуске. С матчером то же самое.
- `io.kotest.datatest.withData` остаётся доступен из Kotest, автоматической проверки стандарта нет.
