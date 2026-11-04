package com.jamiecarl.droneside.data.live

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Matching FPVTrackside event names against the event pickers captured in the AUFPV fixtures. */
class LiveEventMatchTest {

    private fun events(name: String): List<LiveEventRef> {
        val html = requireNotNull(javaClass.getResource("/aufpv/$name")) { "missing fixture $name" }.readText()
        return AufpvParser.parseSnapshot(html)!!.events
    }

    private val cmrc by lazy { events("cmrc-event11-tt-pending.html") }
    private val rebels by lazy { events("rebels-event698.html") }
    private val nationals by lazy { events("nationals-event699-ended.html") }

    @Test
    fun `exact name matches`() {
        assertEquals("CMRC 2026 Racing Series Meet 6", cmrc.matchTracksideEvent("CMRC 2026 Racing Series Meet 6")?.name)
        assertEquals("June Nats Qualifier", rebels.matchTracksideEvent("June Nats Qualifier")?.name)
    }

    @Test
    fun `ignores case and punctuation`() {
        assertEquals(
            "2026 Mission Foods Australian Drone Nationals - Pro Spec",
            nationals.matchTracksideEvent("2026 mission foods australian drone nationals: pro spec")?.name
        )
        assertEquals("May GQ — Qualifying", rebels.matchTracksideEvent("May GQ - Qualifying")?.name)
    }

    @Test
    fun `an exact match beats longer names that contain it`() {
        // "Pro Spec" is also inside "Pro Spec A-Main Eliminations" etc., but those are 2025; the exact 2026 name wins.
        assertEquals("CMRC 2026 Racing Series Meet 9", cmrc.matchTracksideEvent("CMRC 2026 Racing Series Meet 9")?.name)
        assertEquals("2026 Mission Foods Australian Drone Nationals - Pro Spec",
            nationals.matchTracksideEvent("2026 Mission Foods Australian Drone Nationals - Pro Spec")?.name)
    }

    @Test
    fun `a unique partial match links`() {
        val meet5 = cmrc.matchTracksideEvent("CMRC 2026 Racing Series Meet 5")
        assertEquals("CMRC 2026 Racing Series Meet 5 [MultiGP Regional Qualifier]", meet5?.name)
        assertEquals(22, meet5?.id)
    }

    @Test
    fun `an ambiguous partial match gets no link`() {
        // Meet 8 Finals and two "Meet 8 (MultiGP Global Qualifier)" entries.
        assertNull(cmrc.matchTracksideEvent("CMRC 2026 Racing Series Meet 8"))
        // Pro Spec qualifying, A-Main and B-Main eliminations.
        assertNull(nationals.matchTracksideEvent("2025 Mission Foods Australian Drone Nationals - Pro Spec"))
    }

    @Test
    fun `numbers match as whole words`() {
        val events = listOf(LiveEventRef(1, "CMRC 2026 Racing Series Meet 10", live = false))
        assertNull(events.matchTracksideEvent("CMRC 2026 Racing Series Meet 1"))
    }

    @Test
    fun `short names are too vague for a partial match`() {
        assertNull(nationals.matchTracksideEvent("2026 Nationals A Main"))
        assertNull(rebels.matchTracksideEvent("May GQ 2026"))
    }

    @Test
    fun `duplicate exact names prefer the live one`() {
        val events = listOf(
            LiveEventRef(1, "Club Night", live = false),
            LiveEventRef(2, "Club Night", live = true)
        )
        assertEquals(2, events.matchTracksideEvent("Club Night")?.id)
    }

    @Test
    fun `no match`() {
        assertNull(cmrc.matchTracksideEvent("Utah Drone Racing Winter Series"))
        assertNull(cmrc.matchTracksideEvent(""))
        assertNull(cmrc.matchTracksideEvent(null))
    }
}
