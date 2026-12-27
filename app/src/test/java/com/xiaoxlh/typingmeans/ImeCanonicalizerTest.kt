package com.xiaoxlh.typingmeans

import com.xiaoxlh.typingmeans.core.ImeCanonicalizer
import com.xiaoxlh.typingmeans.core.ImeDescriptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ImeCanonicalizerTest {

    @Test
    fun canonicalImeId_stripsSubtypeAndExpandsShortClass() {
        assertEquals("", ImeCanonicalizer.canonicalImeId(null))
        assertEquals("", ImeCanonicalizer.canonicalImeId("   "))
        assertEquals(
            "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            ImeCanonicalizer.canonicalImeId("com.android.inputmethod.latin/.LatinIME")
        )
        assertEquals(
            "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            ImeCanonicalizer.canonicalImeId("com.android.inputmethod.latin/.LatinIME;12345;67890")
        )
        assertEquals(
            "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            ImeCanonicalizer.canonicalImeId(
                "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME;999"
            )
        )
        assertEquals(
            "com.example.ime/com.other.Service",
            ImeCanonicalizer.canonicalImeId("com.example.ime/com.other.Service")
        )
    }

    @Test
    fun parseAndBuildEnabledValue_preservesSubtypesWithoutDuplicates() {
        val raw = "com.android.inputmethod.latin/.LatinIME;101::com.foo/.Bar:com.baz/.Qux;2;3:"
        val parsed = ImeCanonicalizer.parseEnabledEntries(raw)
        assertEquals(
            listOf(
                "com.android.inputmethod.latin/.LatinIME;101",
                "com.foo/.Bar",
                "com.baz/.Qux;2;3"
            ),
            parsed
        )

        val canonical = ImeCanonicalizer.extractCanonicalEnabledIds(parsed)
        assertTrue(
            canonical.contains("com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME")
        )
        assertFalse(canonical.contains("com.android.inputmethod.latin/.LatinIME;101"))

        // Full class name already matches short class name with subtype -> must NOT append!
        val noDup = ImeCanonicalizer.buildEnabledValue(
            parsed,
            "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME"
        )
        assertEquals(
            "com.android.inputmethod.latin/.LatinIME;101:com.foo/.Bar:com.baz/.Qux;2;3",
            noDup
        )

        // New IME is appended
        val appended = ImeCanonicalizer.buildEnabledValue(parsed, "com.new/.Ime")
        assertEquals(
            "com.android.inputmethod.latin/.LatinIME;101:com.foo/.Bar:com.baz/.Qux;2;3:com.new/.Ime",
            appended
        )
    }

    @Test
    fun deduplicateImes_prefersImmEntriesOverServiceEntries() {
        val immList = listOf(
            ImeDescriptor(
                id = "com.android.inputmethod.latin/.LatinIME",
                label = "Android Keyboard (AOSP)"
            ),
            ImeDescriptor(
                id = "com.sohu.inputmethod.sogou/.SogouIME",
                label = "搜狗输入法"
            )
        )
        val serviceList = listOf(
            ImeDescriptor(
                id = "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
                label = "Android Keyboard Duplicate"
            ),
            ImeDescriptor(
                id = "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
                label = "Gboard"
            )
        )

        val merged = ImeCanonicalizer.deduplicateImes(immList, serviceList)
        assertEquals(3, merged.size)
        // IMM standard entry kept first (with its original short ID & label)
        assertEquals("com.android.inputmethod.latin/.LatinIME", merged[0].id)
        assertEquals("Android Keyboard (AOSP)", merged[0].label)
        assertEquals("com.sohu.inputmethod.sogou/.SogouIME", merged[1].id)
        // Missing service entry appended
        assertEquals(
            "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            merged[2].id
        )
        assertEquals("Gboard", merged[2].label)
    }

    @Test
    fun shellQuote_and_shortPackageName() {
        assertEquals("'com.foo/.Ime'", ImeCanonicalizer.shellQuote("com.foo/.Ime"))
        assertEquals("'a'\\''b'", ImeCanonicalizer.shellQuote("a'b"))
        assertEquals("'a; b'", ImeCanonicalizer.shellQuote("a; b"))
        assertEquals(
            "com.android.inputmethod.latin",
            ImeCanonicalizer.shortPackageName("com.android.inputmethod.latin/.LatinIME;42")
        )
        assertEquals("", ImeCanonicalizer.shortPackageName(null))
    }
}
