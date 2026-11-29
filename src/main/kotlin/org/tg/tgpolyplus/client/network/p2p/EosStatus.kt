package org.tg.tgpolyplus.client.network.p2p

sealed class EosStatus {
    data object Connecting : EosStatus()
    data object Ready : EosStatus()
    data class Failed(val reason: String) : EosStatus()
}