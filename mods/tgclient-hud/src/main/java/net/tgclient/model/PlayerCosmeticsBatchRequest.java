package net.tgclient.model;

import java.util.List;

public record PlayerCosmeticsBatchRequest(List<PlayerCosmeticsLookupDto> players) {
}
