package com.dvil.retui.fm

/**
 * The name filter the prompt stands for. Text after a chip belongs to the chip, and text typed in another view
 * no longer counts, so a list is only ever filtered by what the line shows.
 */
internal fun lineFilter(chips: List<String>, text: String, typedIn: String, shown: String): String =
    if (chips.isEmpty() && typedIn == shown) text.trim() else ""

/** The rows whose [name] contains [filter]; rows without a name (parent folder, notices) always stay. */
internal fun <T> rowsNamed(rows: List<T>, filter: String, name: (T) -> String?): List<T> =
    rows.filter { row -> name(row)?.contains(filter, ignoreCase = true) ?: true }
