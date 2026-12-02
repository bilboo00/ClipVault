package com.clipvault.manager.service

import java.util.Locale

/**
 * Localised labels for the *system* text-selection toolbar's copy / paste /
 * cut / select-all actions.
 *
 * The accessibility service cannot read the clipboard on Android 10+ unless the
 * app is focused, so its only signal is `AccessibilityEvent.text` — the label
 * of the clicked view. That label belongs to the system toolbar, so it is
 * translated by the **device** locale, not by the app's (ClipVault ships no
 * translations of its own). Matching only the English words therefore made
 * capture silently do nothing on every non-English device — the F-Droid tester
 * reproduced it on a PT-BR phone, where the toolbar reads "Copiar" / "Colar".
 *
 * Design notes:
 * - Matching is a case-insensitive **substring** test, not token equality:
 *   CJK labels ("复制", "コピー") have no spaces, and some locales append
 *   qualifiers ("Copy image", "Tout copier").
 * - English is always checked, whatever the device locale, so a device set to
 *   a language we don't list still works for English-labelled toolbars.
 * - The table is keyed by ISO language code and falls back to English for
 *   anything unknown, so adding a locale is a one-line change.
 */
internal object ClipboardActionLabels {

    /**
     * True when [text] is (or contains) a copy / paste / cut / select-all
     * label. [locale] defaults to the device locale; tests pass one explicitly.
     */
    fun isCopyAction(text: String, locale: Locale = Locale.getDefault()): Boolean {
        val haystack = text.lowercase(Locale.ROOT).trim()
        if (haystack.isEmpty()) return false
        return forLocale(locale).any { haystack.contains(it) } ||
            ENGLISH.any { haystack.contains(it) }
    }

    /** The label list for [locale], falling back to English when unknown. */
    internal fun forLocale(locale: Locale): List<String> =
        TRANSLATIONS[locale.language.lowercase(Locale.ROOT)] ?: ENGLISH

    /** Lower-case fragments; English is the mandatory fallback. */
    private val ENGLISH = listOf("copy", "paste", "cut", "select all")

    private val TRANSLATIONS: Map<String, List<String>> = mapOf(
        "pt" to listOf("copiar", "colar", "recortar", "selecionar tudo"),
        "es" to listOf("copiar", "pegar", "cortar", "seleccionar todo", "seleccionar todo"),
        "fr" to listOf("copier", "coller", "couper", "tout sélectionner"),
        "de" to listOf("kopieren", "einfügen", "ausschneiden", "alles auswählen"),
        "it" to listOf("copia", "incolla", "taglia", "seleziona tutto"),
        "nl" to listOf("kopiëren", "kopieren", "plakken", "knippen", "alles selecteren"),
        "pl" to listOf("kopiuj", "wklej", "wytnij", "zaznacz wszystko"),
        "ru" to listOf("копировать", "вставить", "вырезать", "выбрать все"),
        "uk" to listOf("копіювати", "вставити", "вирізати", "вибрати все"),
        "tr" to listOf("kopyala", "yapıştır", "kes", "tümünü seç"),
        "ar" to listOf("نسخ", "لصق", "قص", "تحديد الكل"),
        "fa" to listOf("کپی", "چسباندن", "برش", "انتخاب همه"),
        "he" to listOf("העתק", "הדבק", "גזור", "בחר הכול"),
        "hi" to listOf("कॉपी", "पेस्ट", "कट", "सभी चुनें"),
        "bn" to listOf("কপি", "পেস্ট", "কাট", "সব নির্বাচন"),
        "th" to listOf("คัดลอก", "วาง", "ตัด", "เลือกทั้งหมด"),
        "vi" to listOf("sao chép", "dán", "cắt", "chọn tất cả"),
        "id" to listOf("salin", "tempel", "potong", "pilih semua"),
        "ms" to listOf("salin", "tampal", "potong", "pilih semua"),
        "ja" to listOf("コピー", "貼り付け", "切り取り", "すべて選択"),
        "ko" to listOf("복사", "붙여넣기", "오려두기", "전체 선택"),
        "zh" to listOf("复制", "粘贴", "剪切", "全选"),
        "cs" to listOf("kopírovat", "vložit", "vyjmout", "vybrat vše"),
        "sk" to listOf("kopírovať", "vložiť", "vystrihnúť", "vybrať všetko"),
        "hu" to listOf("másolás", "beillesztés", "kivágás", "összes kijelölése"),
        "ro" to listOf("copiază", "lipește", "decupează", "selectează tot"),
        "el" to listOf("αντιγραφή", "επικόλληση", "αποκοπή", "επιλογή όλων"),
        "sv" to listOf("kopiera", "klistra in", "klipp ut", "markera allt"),
        "da" to listOf("kopiér", "indsæt", "klip ud", "vælg alle"),
        "no" to listOf("kopier", "lim inn", "klipp ut", "velg alle"),
        "fi" to listOf("kopioi", "liitä", "leikkaa", "valitse kaikki"),
        "nb" to listOf("kopier", "lim inn", "klipp ut", "velg alle"),
        "sr" to listOf("копирај", "налепи", "исеци", "изабери све"),
        "hr" to listOf("kopiraj", "zalijepi", "izreži", "odaberi sve"),
        "bg" to listOf("копиране", "поставяне", "изрязване", "избиране на всичко"),
        "lt" to listOf("kopijuoti", "įklijuoti", "iškirpti", "žymėti viską"),
        "lv" to listOf("kopēt", "ielīmēt", "izgriezt", "atlasīt visu"),
        "et" to listOf("kopeeri", "kleepi", "lõika", "vali kõik"),
        "ca" to listOf("copia", "enganxa", "retalla", "selecciona-ho tot"),
        "eu" to listOf("kopiatu", "itsatsi", "ebaki", "hautatu guztiak"),
        "gl" to listOf("copiar", "pegar", "cortar", "seleccionar todo"),
        "sw" to listOf("nakili", "bandika", "kata", "chagua zote"),
        "af" to listOf("kopieer", "plak", "knip", "kies almal"),
        "fil" to listOf("kopyahin", "i-paste", "putulin", "piliin lahat"),
        "ta" to listOf("நகலெடு", "ஒட்டு", "வெட்டு", "அனைத்தையும் தேர்ந்தெடு"),
        "te" to listOf("కాపీ", "పేస్ట్", "కత్తిరించు", "అన్నీ ఎంచుకో"),
        "kn" to listOf("ಕಾಪಿ", "ಪೇಸ್ಟ್", "ಕತ್ತರಿಸಿ", "ಎಲ್ಲವನ್ನೂ ಆಯ್ಕೆಮಾಡಿ"),
        "ml" to listOf("കോപ്പി", "പേസ്റ്റ്", "കട്ട്", "എല്ലാം തിരഞ്ഞെടുക്കുക"),
        "mr" to listOf("कॉपी", "पेस्ट", "कट", "सर्व निवडा"),
        "gu" to listOf("કોપી", "પેસ્ટ", "કટ", "બધું પસંદ કરો"),
        "ur" to listOf("کاپی", "پیسٹ", "کٹ", "سب منتخب کریں"),
        "si" to listOf("පිටපත්", "අලවා", "කපන්න", "සියල්ල තෝරන්න"),
        "km" to listOf("ចម្លង", "បិទភ្ជាប់", "កាត់", "ជ្រើសទាំងអស់"),
        "lo" to listOf("ຄັດລອກ", "ວາງ", "ຕັດ", "ເລືອກທັງໝົດ"),
        "my" to listOf("ကူးယူ", "ပူးတွန်", "ဖြတ်", "အားလုံးရွေးချယ်"),
        "ka" to listOf("კოპირება", "ჩასმა", "ამოჭრა", "ყველას შერჩევა"),
        "hy" to listOf("պատճենել", "փակցնել", "կտրել", "ընտրել բոլորը"),
        "az" to listOf("kopyala", "yapışdır", "kəs", "hamısını seç"),
        "kk" to listOf("көшіру", "қою", "қию", "барлығын таңдау"),
        "uz" to listOf("nusxalash", "joylashtirish", "kesish", "hammasini belgilash")
    )
}