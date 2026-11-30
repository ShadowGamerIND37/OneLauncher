package net.tgclient.core.presence;

import java.util.UUID;

public record OnlinePlayer(UUID uuid, String username, boolean onlineAccount, String server) {
}
