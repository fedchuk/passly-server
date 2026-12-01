package com.passly.messaging

import com.passly.application.menu.MenuChangeNotifier
import com.passly.application.menu.MenuChangedEvent
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

@Component
@ConditionalOnBooleanProperty("passly.messaging.kafka-enabled")
class MenuEventKafkaListener(
    private val json: JsonMapper,
    private val notifier: MenuChangeNotifier,
) {

    private val log = LoggerFactory.getLogger(MenuEventKafkaListener::class.java)
    private val handled = RecentEventIds(RECENT_EVENTS)

    @KafkaListener(topics = ["\${passly.messaging.menu-topic}"], groupId = "passly-streams-\${random.uuid}")
    fun onMenuEvent(payload: String) {
        val event = json.readValue(payload, MenuChangedEvent::class.java)
        if (!handled.markIfNew(event.eventId)) {
            log.debug("Skipping duplicate menu event {}", event.eventId)
            return
        }
        notifier.menuChanged(event)
    }

    private companion object {
        const val RECENT_EVENTS = 10_000
    }
}
