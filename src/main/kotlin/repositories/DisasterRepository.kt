package repositories

import models.DisasterEvent

interface DisasterRepository {
    suspend fun save(event: DisasterEvent): Boolean
    suspend fun getAll(): List<DisasterEvent>

    // ✅ NEW (correct dedup key)
    suspend fun findByExternalId(
        externalId: String,
        source: String
    ): DisasterEvent?
}

