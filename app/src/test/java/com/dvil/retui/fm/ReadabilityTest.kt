package com.dvil.retui.fm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadabilityTest {
    private val launcherText = 0xffe7e8e9.toInt()
    private val launcherOutput = 0xff2b2929.toInt()
    private val launcherButton = 0xff302d2d.toInt()
    private val launcherSelection = 0xff564434.toInt()

    @Test fun contrastMatchesWcagExtremes() {
        assertEquals(21.0, Readability.contrast(0xffffffff.toInt(), 0xff000000.toInt()), 0.01)
        assertEquals(1.0, Readability.contrast(launcherOutput, launcherOutput), 0.0001)
    }

    @Test fun readableColoursAreLeftAlone() {
        assertEquals(launcherText, Readability.ensureContrast(launcherText, launcherOutput, Readability.BODY_TEXT))
    }

    @Test fun lowContrastTextIsRaisedToTheMinimum() {
        val dimText = 0xff5a5555.toInt()
        val fixed = Readability.ensureContrast(dimText, launcherOutput, Readability.TEXT)
        assertTrue(Readability.contrast(fixed, launcherOutput) >= Readability.TEXT)
    }

    @Test fun darkTextOnLightBackgroundGetsDarker() {
        val paper = 0xfff2f2f2.toInt()
        val fixed = Readability.ensureContrast(0xffbbbbbb.toInt(), paper, Readability.TEXT)
        assertTrue(Readability.luminance(fixed) < Readability.luminance(0xffbbbbbb.toInt()))
        assertTrue(Readability.contrast(fixed, paper) >= Readability.TEXT)
    }

    @Test fun nearIdenticalSurfacesAreSeparated() {
        val button = Readability.separate(launcherButton, launcherOutput, 1.35)
        assertTrue(Readability.contrast(button, launcherOutput) >= 1.35)
        assertTrue(Readability.luminance(button) > Readability.luminance(launcherButton))
    }

    @Test fun alphaIsPreserved() {
        val translucent = 0x80303030.toInt()
        val fixed = Readability.ensureContrast(translucent, launcherOutput, Readability.TEXT)
        assertEquals(0x80, fixed ushr 24)
    }

    @Test fun markedTintStaysApartFromPageAndCursor() {
        // Page, text (which fills the cursor row) and selection of three themes.
        val themes = listOf(
            Triple(0xffe3e1da.toInt(), 0xff1e1e1c.toInt(), 0xff1e1e1c.toInt()),
            Triple(0xff001206.toInt(), 0xff83c165.toInt(), 0xffff4e40.toInt()),
            Triple(0xff24283b.toInt(), 0xffc0caf5.toInt(), 0xff24283b.toInt())
        )
        for ((page, cursor, selection) in themes) {
            val marked = Readability.soften(Readability.separate(selection, page, 1.6), page, 1.6)
            assertEquals(1.6, Readability.contrast(marked, page), 0.05)
            assertTrue(Readability.contrast(marked, cursor) >= 3.0)
        }
    }

    @Test fun quietSurfacesAreNotSoftened() {
        assertEquals(launcherButton, Readability.soften(launcherButton, launcherOutput, 1.6))
    }

    @Test fun clearSurfacesShowWhatLiesBelow() {
        val app = 0xff24283b.toInt()
        assertEquals(app, Readability.flatten(0, 0, app))
        // Clear, but not black: only the alpha decides.
        assertEquals(app, Readability.flatten(0x00a45bcf, 0x00291734, app))
        assertEquals(0xff102030.toInt(), Readability.flatten(0xff102030.toInt(), 0, app))
    }

    @Test fun halfClearSurfacesAreMixedAndOpaque() {
        assertEquals(0xff7f7f7f.toInt(), Readability.flatten(0x80000000.toInt(), 0xffffffff.toInt()))
        val overWindow = Readability.flatten(0xcc001800.toInt(), 0xcc001b00.toInt(), 0xff001b00.toInt())
        assertEquals(0xff, overWindow ushr 24)
    }

    @Test fun dimTextIsCheckedAsItIsDrawn() {
        val paper = 0xffe3e1da.toInt()
        val dim = 0x961e1e1c.toInt()
        assertTrue(Readability.contrast(Readability.flatten(dim, paper), paper) < Readability.TEXT)
        val fixed = Readability.ensureContrast(Readability.flatten(dim, paper), paper, Readability.TEXT)
        assertTrue(Readability.contrast(fixed, paper) >= Readability.TEXT)
    }

    @Test fun aFullyClearStackIsBlack() {
        assertEquals(0xff000000.toInt(), Readability.flatten(0, 0, 0))
    }

    @Test fun ownColoursSavedAsClearShowTheAppBackground() {
        val app = 0xff24283b.toInt()
        val saved = resolveThemeColor(0xff102030.toInt(), true, 0)
        assertEquals(app, Readability.flatten(saved, 0, app))
    }

    @Test fun selectionStaysDistinctAndItsTextReadable() {
        val selection = Readability.separate(launcherSelection, launcherOutput, 1.6)
        val text = Readability.ensureContrast(launcherText, selection, Readability.TEXT)
        assertTrue(Readability.contrast(selection, launcherOutput) >= 1.6)
        assertTrue(Readability.contrast(text, selection) >= Readability.TEXT)
    }
}
