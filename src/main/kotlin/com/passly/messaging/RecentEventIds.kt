package com.passly.messaging

/**
 * Remembers the ids of the last [capacity] events a consumer has handled.
 *
 * The outbox delivers at least once: if the relay stops after Kafka acknowledged
 * a message but before `published_at` was committed, the same event is sent again.
 * Consumers check every event here and skip the ones they have already handled.
 */
class RecentEventIds(private val capacity: Int) {

    private val seen = object : LinkedHashMap<String, Unit>(capacity, LOAD_FACTOR) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Unit>): Boolean = size > capacity
    }

    init {
        require(capacity > 0) { "Capacity must be positive" }
    }

    /** Returns `true` the first time an id is seen and `false` for a duplicate. */
    @Synchronized
    fun markIfNew(eventId: String): Boolean = seen.putIfAbsent(eventId, Unit) == null

    private companion object {
        const val LOAD_FACTOR = 0.75f
    }
}
