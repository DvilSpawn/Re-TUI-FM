package com.dvil.retui.fm

import org.junit.Assert.assertEquals
import org.junit.Test

class PromptLineTest {
    @Test fun plainTextFiltersTheViewItWasTypedIn() {
        assertEquals("report", lineFilter(emptyList(), " report ", "Download", "Download"))
    }

    @Test fun textLeftFromAnotherViewDoesNotFilter() {
        assertEquals("", lineFilter(emptyList(), "report", "home", "Download"))
    }

    @Test fun textAfterAChipIsNotAFilter() {
        assertEquals("", lineFilter(listOf("search", "image"), "report", "Download", "Download"))
    }

    @Test fun filterMatchesAnyPartOfTheNameInAnyCase() {
        val names = listOf("Report.pdf", "photo.jpg", "old-report.txt")
        assertEquals(listOf("Report.pdf", "old-report.txt"), rowsNamed(names, "REPORT") { it })
        assertEquals(names, rowsNamed(names, "") { it })
        assertEquals(emptyList<String>(), rowsNamed(names, "music") { it })
    }

    @Test fun parentRowAndNoticesStayWhateverIsTyped() {
        val rows = listOf(".." to true, "photo.jpg" to false, "Showing first 5000 matches." to true)
        assertEquals(listOf(rows[0], rows[2]), rowsNamed(rows, "report") { (label, fixed) -> label.takeUnless { fixed } })
    }
}
