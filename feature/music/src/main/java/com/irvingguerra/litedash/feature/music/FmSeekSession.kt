package com.irvingguerra.litedash.feature.music

/** Freeze the confirmed station while the tuner scans. Some firmware does not
 * report the seek bit; a quiet period between frequency callbacks is the fallback. */
internal data class FmSeekSession(
    val initialFrequency: Int,
    val nativeSeen: Boolean = false,
    val nativeActive: Boolean = false,
) {
    val quietDelayAfterFrequency: Long?
        get() = if (nativeActive) null else if (nativeSeen) 400L else 1500L

    fun status(active: Boolean): FmSeekSession = if (active) copy(nativeSeen = true, nativeActive = true)
        else copy(nativeActive = false)

    companion object {
        const val INITIAL_QUIET_MS = 2500L
        const val MAX_WAIT_MS = 30000L
        fun seeking(flags: Int) = flags and 0x80 != 0
    }
}
