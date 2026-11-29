package org.tg.tgpolyplus.events

import org.tg.tgoneconfig.api.event.v1.events.Event
import org.tg.tgpolyplus.client.network.websocket.ClientboundPacket

class WebSocketMessage(val packet: ClientboundPacket) : Event