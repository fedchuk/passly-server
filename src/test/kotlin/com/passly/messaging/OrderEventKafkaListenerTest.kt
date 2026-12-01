package com.passly.messaging

import com.passly.application.order.OrderChangeKind
import com.passly.application.order.OrderChangeNotifier
import com.passly.application.order.OrderChangedEvent
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import java.util.*
import kotlin.test.Test
import kotlin.test.assertEquals

class OrderEventKafkaListenerTest {

    private val json = JsonMapper.builder().addModule(kotlinModule()).build()
    private val notifier = RecordingNotifier()
    private val listener = OrderEventKafkaListener(json, notifier)

    private fun event(eventId: String = UUID.randomUUID().toString()) = OrderChangedEvent(
        eventId = eventId,
        type = OrderChangedEvent.TYPE,
        venueId = UUID.randomUUID().toString(),
        orderId = UUID.randomUUID().toString(),
        tableId = UUID.randomUUID().toString(),
        change = OrderChangeKind.entries.first(),
        stationIds = emptyList(),
        occurredAt = "2026-12-01T10:00:00Z",
    )

    @Test
    fun `an event delivered twice reaches the streams once`() {
        val payload = json.writeValueAsString(event())

        listener.onOrderEvent(payload)
        listener.onOrderEvent(payload)

        assertEquals(1, notifier.received.size)
    }

    @Test
    fun `different events are all passed on`() {
        listener.onOrderEvent(json.writeValueAsString(event()))
        listener.onOrderEvent(json.writeValueAsString(event()))

        assertEquals(2, notifier.received.size)
    }

    private class RecordingNotifier : OrderChangeNotifier {
        val received = mutableListOf<OrderChangedEvent>()

        override fun orderChanged(event: OrderChangedEvent) {
            received += event
        }
    }
}
