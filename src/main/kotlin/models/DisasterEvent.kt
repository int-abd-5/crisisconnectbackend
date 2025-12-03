package models

import kotlinx.serialization.Serializable
import java.time.Instant
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

@Serializable
data class GeoPoint(
    val type: String = "Point",
    val coordinates: List<Double>   // [longitude, latitude]
)

object GeoPointWKTSerializer : KSerializer<GeoPoint> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("GeoPoint", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: GeoPoint) {
        val wkt = "POINT(${value.coordinates[0]} ${value.coordinates[1]})"
        encoder.encodeString(wkt)
    }

    override fun deserialize(decoder: Decoder): GeoPoint {
        val wkt = decoder.decodeString()
        val coords = wkt.removePrefix("POINT(").removeSuffix(")").split(" ")
        val lon = coords[0].toDouble()
        val lat = coords[1].toDouble()
        return GeoPoint(coordinates = listOf(lon, lat))
    }
}



@Serializable
enum class DisasterType {
    EARTHQUAKE,
    THUNDERSTORM,
    TSUNAMI,
    CYCLONE,
    FLOOD
}

@Serializable
enum class Severity {
    GREEN,   // low
    ORANGE,  // medium
    RED      // high
}

@Serializable
data class DisasterEvent(
    val id: String? = null,
    val external_id: String,
    val source: String,
    val disaster_type: String,
    val severity: String? = null,
    @Serializable(with = GeoPointWKTSerializer::class)
    val location: GeoPoint,
    val occurred_at: String? = null,
    val ingested_at: String? = null
)



