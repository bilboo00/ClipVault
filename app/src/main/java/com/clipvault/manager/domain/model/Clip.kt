package com.clipvault.manager.domain.model

import com.clipvault.manager.data.local.entity.ClipEntity
import com.clipvault.manager.data.local.entity.ClipType

data class Clip(
    val id: Long,
    val content: String,
    val type: ClipType,
    val isPinned: Boolean,
    val isFavorite: Boolean,
    val createdAt: Long,
    val sourceLabel: String?,
    val imageUri: String? = null,
    val notes: String? = null,
    val expiresAt: Long? = null,
    val useLimit: Int? = null,
    val useCount: Int = 0,
    val isLocked: Boolean = false
) {
    val preview: String
        get() = if (isLocked) LOCKED_PLACEHOLDER
        else if (content.length <= 120) content else content.take(120) + "…"

    val hasNotes: Boolean
        get() = !notes.isNullOrBlank()

    val hasExpiration: Boolean
        get() = expiresAt != null

    val hasUseLimit: Boolean
        get() = useLimit != null

    /**
     * Full entity mapping, including the metadata that only matters once a
     * clip has been saved: image path, notes, expiry, use limit/count and
     * the lock flag. Undo paths must round-trip every field — a partial
     * copy silently unlocks a deleted clip and drops its notes on restore.
     *
     * [sortOrder] isn't part of [Clip] (it's an ordering detail of the
     * pinned tray), so callers that can read the authoritative row — see
     * `HomeViewModel.delete` — should restore that instead of this copy.
     */
    fun toEntity(): ClipEntity = ClipEntity(
        id = id,
        content = content,
        type = type,
        isPinned = isPinned,
        isFavorite = isFavorite,
        createdAt = createdAt,
        sourceLabel = sourceLabel,
        imageUri = imageUri,
        notes = notes,
        expiresAt = expiresAt,
        useLimit = useLimit,
        useCount = useCount,
        isLocked = isLocked
    )

    companion object {
        const val LOCKED_PLACEHOLDER = "Locked"

        fun fromEntity(e: ClipEntity) = Clip(
            id = e.id,
            content = e.content,
            type = e.type,
            isPinned = e.isPinned,
            isFavorite = e.isFavorite,
            createdAt = e.createdAt,
            sourceLabel = e.sourceLabel,
            imageUri = e.imageUri,
            notes = e.notes,
            expiresAt = e.expiresAt,
            useLimit = e.useLimit,
            useCount = e.useCount,
            isLocked = e.isLocked
        )
    }
}