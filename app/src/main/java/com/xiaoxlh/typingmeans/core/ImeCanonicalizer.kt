package com.xiaoxlh.typingmeans.core

/**
 * Pure Kotlin IME identity canonicalization and shell-safe helpers (no Android dependency).
 * Fixes duplicate IME rows when queryIntentServices emits "pkg/pkg.Cls" while
 * InputMethodManager emits "pkg/.Cls".
 */
data class ImeDescriptor(
    val id: String,
    val label: String,
    val canonicalId: String = ImeCanonicalizer.canonicalImeId(id)
)

object ImeCanonicalizer {

    /**
     * Strips any ";subtype..." suffix and expands shorthand class names ("pkg/.Cls" -> "pkg/pkg.Cls").
     */
    fun canonicalImeId(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val trimmed = raw.trim()
        val semi = trimmed.indexOf(';')
        val withoutSubtype = if (semi >= 0) trimmed.substring(0, semi) else trimmed
        val slash = withoutSubtype.indexOf('/')
        if (slash <= 0 || slash >= withoutSubtype.lastIndex) {
            return withoutSubtype
        }
        val pkg = withoutSubtype.substring(0, slash)
        val cls = withoutSubtype.substring(slash + 1)
        val fullCls = if (cls.startsWith(".")) pkg + cls else cls
        return "$pkg/$fullCls"
    }

    /** Splits a raw enabled_input_methods string on ':', dropping empties and keeping subtypes. */
    fun parseEnabledEntries(raw: String?): List<String> {
        if (raw.isNullOrEmpty()) return emptyList()
        return raw.split(':').filter { it.isNotEmpty() }
    }

    /** Reduces raw enabled_input_methods entries to their canonical component IDs. */
    fun extractCanonicalEnabledIds(entries: List<String>): Set<String> {
        val out = LinkedHashSet<String>()
        for (entry in entries) {
            val canonical = canonicalImeId(entry)
            if (canonical.isNotEmpty()) {
                out.add(canonical)
            }
        }
        return out
    }

    /**
     * Builds the colon-separated enabled_input_methods value, appending idToEnsure
     * only if its canonical ID is not already present (preserving existing subtypes).
     */
    fun buildEnabledValue(existingEntries: List<String>, idToEnsure: String): String {
        val list = existingEntries.filter { it.isNotEmpty() }.toMutableList()
        val targetCanonical = canonicalImeId(idToEnsure)
        if (targetCanonical.isNotEmpty() && targetCanonical !in extractCanonicalEnabledIds(list)) {
            list.add(idToEnsure.trim())
        }
        return list.joinToString(":")
    }

    /**
     * Deduplicates IMEs by canonicalId, preferring InputMethodManager entries first and
     * only appending missing services discovered via queryIntentServices.
     */
    fun deduplicateImes(
        immList: List<ImeDescriptor>,
        serviceList: List<ImeDescriptor>
    ): List<ImeDescriptor> {
        val byCanonical = LinkedHashMap<String, ImeDescriptor>()
        for (item in immList) {
            val key = canonicalImeId(item.id)
            if (key.isNotEmpty() && key !in byCanonical) {
                byCanonical[key] = item.copy(canonicalId = key)
            }
        }
        for (item in serviceList) {
            val key = canonicalImeId(item.id)
            if (key.isNotEmpty() && key !in byCanonical) {
                byCanonical[key] = item.copy(canonicalId = key)
            }
        }
        return byCanonical.values.toList()
    }

    fun shellQuote(s: String): String = "'" + s.replace("'", "'\\''") + "'"

    fun shortPackageName(id: String?): String {
        val canonical = canonicalImeId(id)
        if (canonical.isEmpty()) return ""
        val slash = canonical.indexOf('/')
        return if (slash > 0) canonical.substring(0, slash) else canonical
    }
}
