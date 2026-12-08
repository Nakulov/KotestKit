package io.github.nakulov.kotestkit.serialization

import io.github.nakulov.kotestkit.TestOptions
import io.kotest.assertions.json.FieldComparison
import io.kotest.assertions.json.NumberFormat
import io.kotest.assertions.json.shouldEqualJson
import io.kotest.common.KotestInternal
import io.kotest.core.names.TestNameBuilder
import io.kotest.core.spec.TestDefinitionBuilder
import io.kotest.core.spec.style.TestXMethod
import io.kotest.core.spec.style.scopes.BehaviorSpecRootScope
import io.kotest.core.test.TestScope
import io.kotest.core.test.TestType
import io.kotest.matchers.shouldBe
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.reflect.KType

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
