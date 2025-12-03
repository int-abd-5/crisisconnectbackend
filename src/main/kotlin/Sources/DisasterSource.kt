package sources

import models.DisasterEvent

interface DisasterSource {
    /** Fetches a list of disaster events */
    suspend fun fetchEvents(): List<DisasterEvent>
}
