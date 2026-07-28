package br.com.markineo.pillarSon;

import br.com.markineo.pillar.api.PillarMessage;

public interface IslandProtocol {

    /**
     * The origin node is not carried here: every handler already receives it as
     * {@code MessageContext.senderId()}.
     */
    record IslandLoaded(String islandId) {}

    PillarMessage<IslandLoaded> ISLAND_LOADED = PillarMessage.of("pillarson:island_loaded", IslandLoaded.class);
}
