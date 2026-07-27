package br.com.markineo.pillarSon;

import br.com.markineo.pillar.api.PillarProvider;
import br.com.markineo.pillar.api.lease.ResourceKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;

public class PillarSon extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("PillarSon initialized on Paper! Skyblock scenario ready.");
        
        // Listen for island loading events from other servers
        PillarProvider.get().messaging().listen(IslandProtocol.ISLAND_LOADED, (envelope, context, codec) -> {
            IslandProtocol.IslandLoaded payload = codec.decodePayload(envelope, IslandProtocol.IslandLoaded.class);
            getLogger().info("[Network] Island " + payload.islandId() + " was just loaded on " + payload.serverId());
        });
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("loadisland")) {
            if (args.length == 0) {
                sender.sendMessage("Usage: /loadisland <islandId>");
                return true;
            }
            String islandId = args[0];
            sender.sendMessage("Attempting to load island '" + islandId + "' exclusively on this node...");
            
            // Acquire a lease to ensure no other server loads this island concurrently
            PillarProvider.get().leases().acquire(ResourceKey.of("island:" + islandId), Duration.ofMinutes(5))
                    .thenAccept(lease -> {
                        // The future completes on an async thread. Hop back to Bukkit if needed, 
                        // or just send the success message.
                        sender.sendMessage("§aSuccess! Island " + islandId + " is now locked to this server.");
                        
                        // Let the rest of the network know it's loaded here
                        PillarProvider.get().messaging().broadcast(IslandProtocol.ISLAND_LOADED, 
                                new IslandProtocol.IslandLoaded(islandId, PillarProvider.get().serverId().value()));
                    })
                    .exceptionally(ex -> {
                        sender.sendMessage("§cFailed to load island: " + ex.getMessage());
                        return null;
                    });
            return true;
        }
        
        return false;
    }
}
