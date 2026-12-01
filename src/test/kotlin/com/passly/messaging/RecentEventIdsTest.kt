package com.passly.messaging

import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RecentEventIdsTest {

    @Test
    fun `the first delivery is new and a repeated one is a duplicate`() {
        val ids = RecentEventIds(10)

        assertTrue(ids.markIfNew("a"))
        assertFalse(ids.markIfNew("a"))
        assertTrue(ids.markIfNew("b"))
    }

    @Test
    fun `the oldest ids are forgotten when the capacity is reached`() {
        val ids = RecentEventIds(2)

        ids.markIfNew("a")
        ids.markIfNew("b")
        ids.markIfNew("c")

        assertTrue(ids.markIfNew("a"))
        assertFalse(ids.markIfNew("c"))
    }

    @Test
    fun `capacity must be positive`() {
        assertFailsWith<IllegalArgumentException> { RecentEventIds(0) }
    }
}
