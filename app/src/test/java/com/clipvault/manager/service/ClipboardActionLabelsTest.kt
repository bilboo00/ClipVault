package com.clipvault.manager.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/**
 * The accessibility service can only read `event.text` — the label of the
 * clicked view. On Android that label is the *system* text-selection toolbar
 * ("Copy" / "Copiar" / "复制" …), so it is localised by the device locale, not
 * by the app. Matching only English therefore broke capture on every
 * non-English device (F-Droid tester report, MR !46184, PT-BR).
 */
class ClipboardActionLabelsTest {

    private fun matches(text: String, locale: Locale) =
        ClipboardActionLabels.isCopyAction(text, locale)

    @Test
    fun englishLabelsStillMatch() {
        assertTrue(matches("Copy", Locale.ENGLISH))
        assertTrue(matches("Paste", Locale.ENGLISH))
        assertTrue(matches("Cut", Locale.ENGLISH))
        assertTrue(matches("Select all", Locale.ENGLISH))
        assertTrue(matches("COPY", Locale.ENGLISH))
        assertFalse(matches("Share", Locale.ENGLISH))
    }

    @Test
    fun portugueseLabelsMatch() {
        val pt = Locale("pt", "BR")
        assertTrue(matches("Copiar", pt))
        assertTrue(matches("Colar", pt))
        assertTrue(matches("Recortar", pt))
        assertTrue(matches("Selecionar tudo", pt))
        assertFalse(matches("Compartilhar", pt))
    }

    @Test
    fun otherLocalesMatch() {
        assertTrue(matches("Copiar", Locale("es")))
        assertTrue(matches("Copier", Locale("fr")))
        assertTrue(matches("Kopieren", Locale("de")))
        assertTrue(matches("Copia", Locale("it")))
        assertTrue(matches("Копировать", Locale("ru")))
        assertTrue(matches("نسخ", Locale("ar")))
        assertTrue(matches("कॉपी करें", Locale("hi")))
        assertTrue(matches("コピー", Locale("ja")))
        assertTrue(matches("복사", Locale("ko")))
        assertTrue(matches("复制", Locale("zh", "CN")))
        assertTrue(matches("Kopyala", Locale("tr")))
        assertTrue(matches("Kopiuj", Locale("pl")))
        assertTrue(matches("Kopiëren", Locale("nl")))
        assertTrue(matches("Sao chép", Locale("vi")))
        assertTrue(matches("คัดลอก", Locale("th")))
        assertTrue(matches("Salin", Locale("id")))
    }

    @Test
    fun unknownLocaleFallsBackToEnglish() {
        // A locale we ship no table for must still match English labels.
        val unknown = Locale("xx", "YY")
        assertTrue(matches("Copy", unknown))
        assertTrue(matches("Paste", unknown))
    }

    @Test
    fun matchingIgnoresCaseAndSurroundingWhitespace() {
        assertTrue(matches("  CoPy  ", Locale.ENGLISH))
        assertTrue(matches("Copy\n", Locale.ENGLISH))
    }

    @Test
    fun japaneseAndChineseMatchWithoutSpaces() {
        // CJK labels are single tokens with no word boundaries — a plain
        // substring test is required, not a token equality check.
        assertTrue(matches("コピー", Locale("ja")))
        assertTrue(matches("复制", Locale("zh", "CN")))
    }

    @Test
    fun unrelatedTextDoesNotMatch() {
        assertFalse(matches("", Locale.ENGLISH))
        assertFalse(matches("Scroll to top", Locale.ENGLISH))
        assertFalse(matches("Share", Locale.ENGLISH))
    }

    @Test
    fun substringMatchAcceptsCompoundLabels() {
        // Deliberate: matching is substring-based so "Copy image" and
        // "Tout copier" work. The cost is a harmless extra clipboard read for
        // a label like "Copying files…", which the debounce absorbs.
        assertTrue(matches("Copy image", Locale.ENGLISH))
        assertTrue(matches("Tout copier", Locale("fr")))
    }
}