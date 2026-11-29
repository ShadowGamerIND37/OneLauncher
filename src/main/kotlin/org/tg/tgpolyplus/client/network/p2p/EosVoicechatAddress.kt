package org.tg.tgpolyplus.client.network.p2p

import org.tg.tgpolyplus.client.network.eos.EosProductUserId
import java.net.SocketAddress

internal data class EosVoicechatAddress(val remote: EosProductUserId) : SocketAddress()
