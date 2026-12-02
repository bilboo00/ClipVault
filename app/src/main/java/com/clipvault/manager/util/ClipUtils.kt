package com.clipvault.manager.util

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/**
 * Shared clipboard-copy / share helpers.
 *
 * Image clips carry an internal file path ([imagePath]); copying or sharing
 * them must produce the actual image via a content:// URI with a read grant —
 * otherwise other apps would see a `file://` path or the literal "[Image]"
 * text. Text clips fall back to plain text.
 */
object ClipUtils {

    /** Plain text of the current primary clip plus its sensitivity flag. */
    data class ClipboardSnapshot(val text: String, val isSensitive: Boolean)

    /**
     * True when the producing app marked this clip as sensitive via
     * `ClipDescription.EXTRA_IS_SENSITIVE` (Android 13+ password managers set
     * it automatically). ClipVault must never persist such clips to history.
     *
     * The key is inlined as a literal instead of referencing the API-33
     * constant field, so this is safe on every supported runtime (minSdk 26)
     * and also honours apps that set the raw key on older versions.
     * [ClipDescription.getExtras] exists since API 24.
     */
    fun isMarkedSensitive(clip: ClipData?): Boolean {
        val extras = clip?.description?.extras ?: return false
        return try {
            extras.getBoolean(EXTRA_IS_SENSITIVE, false)
        } catch (_: Exception) {
            false
        }
    }

    /** Mirror of `android.content.ClipDescription.EXTRA_IS_SENSITIVE` (API 33). */
    private const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

    /**
     * One read of the current primary clip: its plain text plus whether the
     * producing app marked it sensitive.
     *
     * Every code path that persists a clipboard entry must go through here, so
     * the `EXTRA_IS_SENSITIVE` check can't be forgotten on a new capture site
     * (the tile / bubble launch path once bypassed it entirely).
     *
     * Returns null when there is no primary clip, it holds no items, or the
     * clipboard manager is unavailable.
     */
    fun readPrimaryClip(context: Context): ClipboardSnapshot? {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return null
        val clip = cm.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        val item = clip.getItemAt(0) ?: return null
        // Prefer the item's plain-text payload. An item that only carries a URI
        // (image / file share) coerces to its "content://…" string, which is
        // not clipboard text — persisting it litters history with URI junk.
        // Image capture belongs to ClipboardMonitorService, which copies the
        // actual bytes instead.
        val text = item.text?.toString() ?: run {
            if (item.uri != null) return null
            item.coerceToText(context)?.toString()
        } ?: return null
        return ClipboardSnapshot(text = text, isSensitive = isMarkedSensitive(clip))
    }

    private fun imageUriFor(context: Context, imagePath: String): android.net.Uri? =
        if (File(imagePath).exists()) {
            runCatching {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    File(imagePath)
                )
            }.getOrNull()
        } else null

    fun clipDataFor(context: Context, content: String, imagePath: String?): ClipData {
        val imageUri = imagePath?.let { imageUriFor(context, it) }
        return if (imageUri != null) {
            ClipData.newUri(context.contentResolver, "clip", imageUri)
        } else {
            ClipData.newPlainText("clip", content)
        }
    }

    fun copyToClipboard(context: Context, content: String, imagePath: String? = null) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(clipDataFor(context, content, imagePath))
    }

    fun shareClip(context: Context, content: String, imagePath: String?) {
        val imageUri = imagePath?.let { imageUriFor(context, it) }
        val intent = if (imageUri != null) {
            Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, content)
            }
        }
        context.startActivity(Intent.createChooser(intent, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
