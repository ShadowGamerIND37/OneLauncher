package org.tg.tgpolyplus.client.network.p2p

import org.tg.tgpolyplus.client.network.eos.EosP2PSocketId
import org.tg.tgpolyplus.client.network.eos.EosProductUserId
import java.net.SocketAddress

data class EosP2PAddress(val user: EosProductUserId, val socket: EosP2PSocketId) : SocketAddress() {
    override fun toString(): String = "eos-p2p://${user.raw}/${socket.name}"
}
