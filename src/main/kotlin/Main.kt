import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.*
import models.DisasterEvent
import models.DisasterType
import models.Severity
import java.time.Instant
import sources.MockDisasterSource
import sources.DisasterSource
import services.DisasterService
import repositories.MockDisasterRepository
import kotlinx.serialization.Serializable
import models.GeoPoint
import repositories.SupabaseDisasterRepository
import repositories.DisasterRepository
import io.ktor.client.*
import io.ktor.client.engine.cio.*
@Serializable
data class IngestResponse(
    val new_events_count: Int,
    val new_events: List<DisasterEvent>
)

fun main() {

    // ------------------------
    // Initialize Supabase repository and DisasterService
    // ------------------------
    val supabaseUrl = "https://pajnukvjxmwhdglngkyc.supabase.co"
    val supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InBham51a3ZqeG13aGRnbG5na3ljIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc2NDM1NDYyOCwiZXhwIjoyMDc5OTMwNjI4fQ.nuHIYbyPSxGODp3LheKelvAPi1ChFMTK2xuT9_5dQgQ"
    val client = HttpClient(CIO) {
        install(io.ktor.client.plugins.contentnegotiation.ContentNegotiation) {
            json()
        }
    }

    val supabaseRepo: SupabaseDisasterRepository = SupabaseDisasterRepository(
        client = client,
        supabaseUrl = supabaseUrl,
        supabaseKey = supabaseKey
    )

    val supabaseService = DisasterService(MockDisasterSource(), supabaseRepo)


    embeddedServer(Netty, port = 8080) {
        install(ContentNegotiation) {
            json()
        }
        routing {
            // ------------------------
            // Simple greeting
            // ------------------------
            get("/") {
                call.respondText("Hello from Kotlin + Ktor!", ContentType.Text.Plain)
            }

            get("/user") {
                call.respond(mapOf("name" to "Abdullah", "role" to "Android Developer"))
            }

            // ------------------------
            // Static disasters (example)
            // ------------------------
            get("/disasters") {
                val disasters = listOf(
                    DisasterEvent(
                        external_id = "static-1",
                        source = "static",
                        disaster_type = "EARTHQUAKE",
                        severity = "RED",
                        location = GeoPoint(coordinates = listOf(-118.25, 34.05)),
                        occurred_at = Instant.now().toString()
                    ),
                    DisasterEvent(
                        external_id = "static-2",
                        source = "static",
                        disaster_type = "TSUNAMI",
                        severity = "ORANGE",
                        location = GeoPoint(coordinates = listOf(139.69, 35.68)),
                        occurred_at = Instant.now().toString()
                    ),
                    DisasterEvent(
                        external_id = "static-3",
                        source = "static",
                        disaster_type = "FLOOD",
                        severity = "GREEN",
                        location = GeoPoint(coordinates = listOf(-0.13, 51.51)),
                        occurred_at = Instant.now().toString()
                    )
                )

                call.respond(disasters)
            }


            // ------------------------
            // Mock endpoints
            // ------------------------
            get("/fetch-mock") {
                val source = MockDisasterSource()
                val events = source.fetchEvents()
                call.respond(events)
            }

            get("/ingest-mock") {
                val source: DisasterSource = MockDisasterSource()
                val repo = MockDisasterRepository()
                val service = DisasterService(source, repo)

                val newEvents = service.ingest()
                val response = IngestResponse(
                    new_events_count = newEvents.size,
                    new_events = newEvents
                )
                call.respond(response)
            }

            // ------------------------
            // Supabase endpoints
            // ------------------------
            get("/fetch-supabase") {
                val events = supabaseService.fetchAll()
                call.respond(events)
            }

            get("/ingest-supabase") {

                val supabaseService = DisasterService(MockDisasterSource(), supabaseRepo)
                val newEvents = supabaseService.ingest()
                val response = IngestResponse(
                    new_events_count = newEvents.size,
                    new_events = newEvents
                )
                call.respond(response)
            }
        }
    }.start(wait = true)
}
