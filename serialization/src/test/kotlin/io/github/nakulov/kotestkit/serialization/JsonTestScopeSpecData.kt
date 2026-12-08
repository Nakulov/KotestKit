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
