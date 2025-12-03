package sources

import models.DisasterEvent
import models.GeoPoint
import java.time.Instant

class MockDisasterSource : DisasterSource {

    override suspend fun fetchEvents(): List<DisasterEvent> {
        return listOf(
            DisasterEvent(
                external_id = "mock-1",
                source = "mock",
                disaster_type = "EARTHQUAKE",
                severity = "RED",
                location = GeoPoint(coordinates = listOf(67.0011, 24.8607)),
                occurred_at = Instant.now().toString()
            ),
            DisasterEvent(
                external_id = "mock-2",
                source = "mock",
                disaster_type = "FLOOD",
                severity = "ORANGE",
                location = GeoPoint(coordinates = listOf(74.3587, 31.5204)),
                occurred_at = Instant.now().toString()
            ),
            DisasterEvent(
                external_id = "mock-3",
                source = "mock",
                disaster_type = "TSUNAMI",
                severity = "RED",
                location = GeoPoint(coordinates = listOf(66.9900, 24.8600)),
                occurred_at = Instant.now().toString()
            )
        )
    }
}
