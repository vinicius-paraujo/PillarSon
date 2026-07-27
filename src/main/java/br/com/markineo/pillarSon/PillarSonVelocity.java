package br.com.markineo.pillarSon;

import br.com.markineo.pillar.api.PillarProvider;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import org.slf4j.Logger;
import javax.inject.Inject;

@Plugin(id = "pillarson", name = "PillarSon", version = "1.0", dependencies = {@Dependency(id = "pillar")})
public class PillarSonVelocity {

    private final Logger logger;

    @Inject
    public PillarSonVelocity(Logger logger) {
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        logger.info("Initializing PillarSon on Velocity...");
        PillarProvider.get().messaging().listen(IslandProtocol.ISLAND_LOADED, (envelope, context, codec) -> {
            IslandProtocol.IslandLoaded payload = codec.decodePayload(envelope, IslandProtocol.IslandLoaded.class);
            logger.info("[Network Alert] Island {} was just loaded on {}!", payload.islandId(), payload.serverId());
        });
    }
}
