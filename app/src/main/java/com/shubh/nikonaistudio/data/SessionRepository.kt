package com.shubh.nikonaistudio.data

import com.shubh.nikonaistudio.data.db.PhotoSessionDao
import com.shubh.nikonaistudio.data.db.PhotoSessionEntity
import com.shubh.nikonaistudio.domain.EditHistory
import com.shubh.nikonaistudio.domain.PhotoSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Persists imported-photo references and their JSON operation stacks in Room.
 */
class SessionRepository(
    private val dao: PhotoSessionDao,
    private val photoStorage: PhotoStorage,
) {
    fun observeSessions(): Flow<List<PhotoSession>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    suspend fun getSession(id: String): PhotoSession? = dao.getById(id)?.toDomain()

    suspend fun createSession(
        imported: PhotoStorage.ImportedFile,
        width: Int,
        height: Int,
        now: Long = System.currentTimeMillis(),
    ): PhotoSession {
        val session = PhotoSession(
            id = imported.id,
            originalPath = imported.file.absolutePath,
            displayName = imported.displayName,
            importedAt = now,
            updatedAt = now,
            width = width,
            height = height,
            fileSizeBytes = imported.sizeBytes,
            history = EditHistory.default(),
        )
        dao.upsert(session.toEntity())
        return session
    }

    suspend fun saveHistory(
        session: PhotoSession,
        history: EditHistory,
        now: Long = System.currentTimeMillis(),
    ): PhotoSession {
        val updated = session.copy(history = history, updatedAt = now)
        dao.upsert(updated.toEntity())
        return updated
    }

    suspend fun deleteSession(session: PhotoSession) {
        dao.deleteById(session.id)
        photoStorage.deleteOriginal(session.originalPath)
    }

    private fun PhotoSessionEntity.toDomain(): PhotoSession = PhotoSession(
        id = id,
        originalPath = originalPath,
        displayName = displayName,
        importedAt = importedAt,
        updatedAt = updatedAt,
        width = width,
        height = height,
        fileSizeBytes = fileSizeBytes,
        history = HistoryCodec.decode(historyJson),
    )

    private fun PhotoSession.toEntity(): PhotoSessionEntity = PhotoSessionEntity(
        id = id,
        originalPath = originalPath,
        displayName = displayName,
        importedAt = importedAt,
        updatedAt = updatedAt,
        width = width,
        height = height,
        fileSizeBytes = fileSizeBytes,
        historyJson = HistoryCodec.encode(history),
    )
}
