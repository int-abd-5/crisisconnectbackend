package repositories

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import models.DisasterEvent
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put



import models.GeoPoint
import models.GeoPointWKTSerializer




abstract class SupabaseDisasterRepository(
    private val client: HttpClient,
    private val supabaseUrl: String,
    private val supabaseKey: String
) : DisasterRepository{

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    /** SAVE (POST) a DisasterEvent to Supabase */
    override suspend fun save(event: DisasterEvent): Boolean {
        val jsonBody = json.encodeToString(event)

        val response = client.post("$supabaseUrl/rest/v1/disaster_events") {
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            header("Content-Type", "application/json")
            header("Prefer", "return=minimal") // optional
            setBody(jsonBody)
        }

        println("POST response: ${response.status}, body: ${response.bodyAsText()}")
        return response.status.value in 200..299
    }

    /** GET all DisasterEvents from Supabase */
    override suspend fun getAll(): List<DisasterEvent> {
        val response: HttpResponse = client.get("$supabaseUrl/rest/v1/disaster_events") {
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            header("Content-Type", "application/json")
        }

        val body = response.bodyAsText()
        println("GET response: ${response.status}, body: $body")

        // Decode JSON array directly into DisasterEvent objects
        return json.decodeFromString(body)
    }

    /** GET single DisasterEvent by external_id */
    suspend fun getByExternalId(externalId: String): DisasterEvent? {
        val response: HttpResponse = client.get("$supabaseUrl/rest/v1/disaster_events") {
            header("apikey", supabaseKey)
            header("Authorization", "Bearer $supabaseKey")
            header("Content-Type", "application/json")
            url {
                parameters.append("external_id", "eq.$externalId")
                parameters.append("limit", "1")
            }
        }

        val body = response.bodyAsText()
        if (body == "[]") return null

        return json.decodeFromString<List<DisasterEvent>>(body).firstOrNull()
    }
}

