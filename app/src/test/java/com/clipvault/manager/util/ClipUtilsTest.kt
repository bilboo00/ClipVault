package com.clipvault.manager.util

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipUtilsTest {

    private fun clipWithExtras(extras: PersistableBundle?): ClipData {
        val desc = mockk<ClipDescription>()
        every { desc.extras } returns extras
        val clip = mockk<ClipData>()
        every { clip.description } returns desc
        return clip
    }

    @Test
    fun isMarkedSensitive_trueWhenProducerSetsExtra() {
        val extras = mockk<PersistableBundle>()
        every { extras.getBoolean("android.content.extra.IS_SENSITIVE", false) } returns true

        assertTrue(ClipUtils.isMarkedSensitive(clipWithExtras(extras)))
    }

    @Test
    fun isMarkedSensitive_falseWhenFlagIsFalse() {
        val extras = mockk<PersistableBundle>()
        every { extras.getBoolean("android.content.extra.IS_SENSITIVE", false) } returns false

        assertFalse(ClipUtils.isMarkedSensitive(clipWithExtras(extras)))
    }

    @Test
    fun isMarkedSensitive_falseWhenExtrasNull() {
        assertFalse(ClipUtils.isMarkedSensitive(clipWithExtras(null)))
    }

    @Test
    fun isMarkedSensitive_falseWhenClipNullOrDescriptionNull() {
        assertFalse(ClipUtils.isMarkedSensitive(null))

        val clip = mockk<ClipData>()
        every { clip.description } returns null
        assertFalse(ClipUtils.isMarkedSensitive(clip))
    }

    // ── readPrimaryClip ──────────────────────────────────────────────

    private fun stubClipboard(
        text: String = "",
        sensitive: Boolean = false,
        itemCount: Int = 1,
        withClip: Boolean = true,
        itemText: String? = text,
        itemUri: android.net.Uri? = null
    ): Context {
        val extras = mockk<PersistableBundle>()
        every { extras.getBoolean(EXTRA_IS_SENSITIVE, false) } returns sensitive
        val desc = mockk<ClipDescription>()
        every { desc.extras } returns extras
        val clip = mockk<ClipData>(relaxed = true)
        every { clip.description } returns desc
        every { clip.itemCount } returns itemCount
        if (itemCount > 0) {
            val item = mockk<ClipData.Item>(relaxed = true)
            every { clip.getItemAt(0) } returns item
            every { item.text } returns itemText
            every { item.uri } returns itemUri
            every { item.coerceToText(any()) } returns (itemText ?: "")
        }
        val cm = mockk<ClipboardManager>()
        every { cm.primaryClip } returns if (withClip) clip else null
        val context = mockk<Context>()
        every { context.getSystemService(Context.CLIPBOARD_SERVICE) } returns cm
        return context
    }

    @Test
    fun readPrimaryClip_returnsTextAndSensitivity() {
        val context = stubClipboard(text = "hunter2", sensitive = true)

        val snapshot = ClipUtils.readPrimaryClip(context)

        assertEquals("hunter2", snapshot?.text)
        assertTrue(snapshot!!.isSensitive)
    }

    @Test
    fun readPrimaryClip_nonSensitiveClipReportsFalse() {
        val context = stubClipboard(text = "hello", sensitive = false)

        val snapshot = ClipUtils.readPrimaryClip(context)

        assertEquals("hello", snapshot?.text)
        assertFalse(snapshot!!.isSensitive)
    }

    @Test
    fun readPrimaryClip_nullWhenClipboardEmpty() {
        val context = stubClipboard(withClip = false)

        assertNull(ClipUtils.readPrimaryClip(context))
    }

    @Test
    fun readPrimaryClip_nullWhenNoItems() {
        val context = stubClipboard(text = "", sensitive = false, itemCount = 0)

        assertNull(ClipUtils.readPrimaryClip(context))
    }

    @Test
    fun readPrimaryClip_nullWhenClipboardManagerUnavailable() {
        val context = mockk<Context>()
        every { context.getSystemService(Context.CLIPBOARD_SERVICE) } returns null

        assertNull(ClipUtils.readPrimaryClip(context))
    }

    @Test
    fun readPrimaryClip_uriOnlyItemIsIgnored() {
        // An image/file share: coerceToText() would return "content://…", which
        // must never be persisted as if it were clipboard text.
        val context = stubClipboard(itemText = null, itemUri = mockk(relaxed = true))

        assertNull(ClipUtils.readPrimaryClip(context))
    }

    @Test
    fun readPrimaryClip_prefersPlainTextWhenItemCarriesBothTextAndUri() {
        val context = stubClipboard(itemText = "real text", itemUri = mockk(relaxed = true))

        val snapshot = ClipUtils.readPrimaryClip(context)

        assertEquals("real text", snapshot?.text)
    }

    private companion object {
        const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"
    }
}
