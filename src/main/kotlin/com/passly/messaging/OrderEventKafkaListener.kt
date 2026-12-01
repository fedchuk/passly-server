package com.passly.messaging

import com.passly.application.order.OrderChangeNotifier
import com.passly.application.order.OrderChangedEvent
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
@ConditionalOnBooleanProperty("passly.messaging.kafka-enabled")
class OrderEventKafkaListener(
    private val json: JsonMapper,
    private val notifier: OrderChangeNotifier,
) {

    private val log = LoggerFactory.getLogger(OrderEventKafkaListener::class.java)
    private val handled = RecentEventIds(RECENT_EVENTS)

    @KafkaListener(topics = ["\${passly.messaging.order-topic}"], groupId = "passly-order-streams-\${random.uuid}")
    fun onOrderEvent(payload: String) {
        val event = json.readValue(payload, OrderChangedEvent::class.java)
        if (!handled.markIfNew(event.eventId)) {
            log.debug("Skipping duplicate order event {}", event.eventId)
            return
        }
        notifier.orderChanged(event)
    }

    private companion object {
        const val RECENT_EVENTS = 10_000
    }
}
