package com.irvingguerra.litedash.feature.music

import org.junit.Assert.*
import org.junit.Test

class FmSeekSessionTest {
    @Test fun nativeSeekBit() {
        assertTrue(FmSeekSession.seeking(0x84))
        assertFalse(FmSeekSession.seeking(0x04))
    }

    @Test fun confirmedFrequencyStaysFixedUntilNativeSeekCompletes() {
        val pending = FmSeekSession(9790)
        val scanning = pending.status(true)
        assertEquals(9790, scanning.initialFrequency)
        assertNull(scanning.quietDelayAfterFrequency)
        val complete = scanning.status(false)
        assertEquals(9790, complete.initialFrequency)
        assertEquals(400L, complete.quietDelayAfterFrequency ?: -1L)
    }

    @Test fun quietFallbackForFirmwareWithoutStatusFlag() {
        val pending = FmSeekSession(10270)
        assertEquals(1500L, pending.quietDelayAfterFrequency ?: -1L)
        assertEquals(1500L, pending.status(false).quietDelayAfterFrequency ?: -1L)
        assertFalse(pending.nativeSeen)
    }
}
