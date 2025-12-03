package repositories

import models.DisasterEvent

class MockDisasterRepository : DisasterRepository {

    private val storage = mutableListOf<DisasterEvent>()

    override suspend fun save(event: DisasterEvent): Boolean {
        // Deduplication based on external_id + source
        if (
            storage.any {
                it.external_id == event.external_id &&
                        it.source == event.source
            }
        ) return false

        storage.add(event)
        return true
    }

    override suspend fun getAll(): List<DisasterEvent> {
        return storage.toList()
    }

    override suspend fun findByExternalId(
        externalId: String,
        source: String
    ): DisasterEvent? {
        return storage.firstOrNull {
            it.external_id == externalId &&
                    it.source == source
        }
    }
}
