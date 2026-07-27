package br.com.markineo.pillarSon;

import br.com.markineo.pillar.api.PillarMessage;

public interface IslandProtocol {
    record IslandLoaded(String islandId, String serverId) {}
    PillarMessage<IslandLoaded> ISLAND_LOADED = PillarMessage.of("pillarson:island_loaded", IslandLoaded.class);
}
