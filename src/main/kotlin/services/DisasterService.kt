package services

import models.DisasterEvent
import repositories.DisasterRepository
import sources.DisasterSource

class DisasterService(
    private val source: DisasterSource,
    private val repository: DisasterRepository
) {
    suspend fun ingest(): List<DisasterEvent> {
        val events = source.fetchEvents()
        val saved = mutableListOf<DisasterEvent>()

        for (event in events) {
            // ✅ Dedup by external_id + source
            val existing = repository.findByExternalId(
                event.external_id,
                event.source
            )

            if (existing == null) {
                val success = repository.save(event)
                if (success) {
                    saved.add(event)
                }
            }
        }
        return saved
    }

    suspend fun fetchAll(): List<DisasterEvent> {
        return repository.getAll()
    }
}

