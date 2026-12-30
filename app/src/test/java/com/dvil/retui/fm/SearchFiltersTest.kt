package com.dvil.retui.fm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchFiltersTest {
    @Test fun parsesSizeAndAgeFiltersWithoutConsumingSearchTerms() {
        val filters = parseSearchFilters(listOf("report", "size>1M", "older>7d", "pdf"), 1_000_000_000L)
        assertEquals(listOf("report", "pdf"), filters.terms)
        assertEquals(1_048_577L, filters.minBytes)
        assertNull(filters.maxBytes)
        assertEquals(395_200_000L, filters.modifiedBefore)
    }

    @Test fun pastSearchesKeepTheNewestTenWithoutRepeats() {
        val past = (1..10).map { "file$it" }
        assertEquals(listOf("file3") + past.minus("file3"), addSearch(past, "file3"))
        assertEquals(listOf("new") + past.take(9), addSearch(past, "new"))
    }

    @Test fun aPastSearchRunsWithTheSameFilters() {
        val typed = "* image size>10M newer>7d"
        val saved = readSearches(addSearch(emptyList(), typed).joinToString("\n")).single()
        assertEquals(parseSearchFilters(typed.split(" "), 1_000_000_000L), parseSearchFilters(saved.split(" "), 1_000_000_000L))
        assertEquals(listOf("*", "image"), parseSearchFilters(saved.split(" "), 1_000_000_000L).terms)
    }
}
