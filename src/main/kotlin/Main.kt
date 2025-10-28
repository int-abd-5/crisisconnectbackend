import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.http.*

fun main() {
    embeddedServer(Netty, port = 8080) {
        install(ContentNegotiation) {
            json()
        }
        routing {
            get("/") {
                call.respondText("Hello from Kotlin + Ktor!", ContentType.Text.Plain)
            }
            get("/user") {
                call.respond(mapOf("name" to "Abdullah", "role" to "Android Developer"))
            }
        }
    }.start(wait = true)
}
