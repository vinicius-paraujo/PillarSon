package br.com.markineo.pillarSon;

import br.com.markineo.pillar.api.PillarProvider;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import org.slf4j.Logger;
import com.google.inject.Inject;

@Plugin(id = "pillarson", name = "PillarSon", version = "1.0", dependencies = {@Dependency(id = "pillar")})
public class PillarSonVelocity {

    private final Logger logger;

    @Inject
    public PillarSonVelocity(Logger logger) {
        this.logger = logger;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        PillarProvider.get().messaging().listen(IslandProtocol.ISLAND_LOADED, (payload, context) ->
                logger.info("Island {} was claimed by {}", payload.islandId(), context.senderId()));
    }
}
