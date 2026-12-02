package com.example.runup.data.tracking

class AnchorRecovery(
    private val filter: LocationFilter = LocationFilter(),
    private val requiredSamples: Int = DEFAULT_REQUIRED_SAMPLES
) {

    private var lastRejected: LocationSample? = null
    private var consistentRejections = 0

    fun onSpeedRejected(sample: LocationSample): Boolean {
        val previous = lastRejected
        consistentRejections = if (previous != null && isConsistent(previous, sample)) {
            consistentRejections + 1
        } else {
            1
        }
        lastRejected = sample
        if (consistentRejections < requiredSamples) return false
        reset()
        return true
    }

    fun reset() {
        lastRejected = null
        consistentRejections = 0
    }

    private fun isConsistent(previous: LocationSample, candidate: LocationSample): Boolean =
        when (val result = filter.evaluate(previous, candidate)) {
            is FilterResult.Accepted -> true
            is FilterResult.Rejected -> result.reason == RejectReason.NO_MOVEMENT
        }

    companion object {
        const val DEFAULT_REQUIRED_SAMPLES = 5
    }
}
