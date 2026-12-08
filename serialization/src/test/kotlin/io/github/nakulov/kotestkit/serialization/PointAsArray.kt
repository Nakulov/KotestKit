package io.github.nakulov.kotestkit.serialization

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
