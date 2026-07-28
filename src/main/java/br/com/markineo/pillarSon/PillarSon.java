package br.com.markineo.pillarSon;

import br.com.markineo.pillar.api.PillarProvider;
import br.com.markineo.pillar.api.lease.ResourceKey;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;

public class PillarSon extends JavaPlugin {

    private static final Duration LEASE_TTL = Duration.ofMinutes(5);

    @Override
    public void onEnable() {
        PillarProvider.get().messaging().listen(IslandProtocol.ISLAND_LOADED, (payload, context) ->
                getLogger().info("Island " + payload.islandId() + " was claimed by " + context.senderId()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("loadisland")) {
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /loadisland <islandId>", NamedTextColor.RED));
            return true;
        }

        String islandId = args[0];
        sender.sendMessage(Component.text("Claiming island '" + islandId + "'...", NamedTextColor.GRAY));

        PillarProvider.get().leases().acquire(new ResourceKey("island:" + islandId), LEASE_TTL)
                .thenAccept(lease -> {
                    if (lease.isEmpty()) {
                        reply(sender, Component.text(
                                "Island " + islandId + " is already held by another node.", NamedTextColor.YELLOW));
                        return;
                    }
                    reply(sender, Component.text(
                            "Island " + islandId + " is now held by this node.", NamedTextColor.GREEN));
                    announce(islandId);
                })
                .exceptionally(error -> {
                    reply(sender, Component.text(
                            "Could not claim island " + islandId + ": " + error.getMessage(), NamedTextColor.RED));
                    return null;
                });
        return true;
    }

    /**
     * Losing this broadcast leaves the fleet believing the island is unclaimed while
     * this node holds it, so the failure is surfaced rather than dropped.
     */
    private void announce(String islandId) {
        PillarProvider.get().messaging()
                .broadcast(IslandProtocol.ISLAND_LOADED, new IslandProtocol.IslandLoaded(islandId))
                .exceptionally(error -> {
                    getLogger().warning("Claimed island " + islandId
                            + " but could not notify the fleet: " + error.getMessage());
                    return null;
                });
    }

    /**
     * Lease callbacks complete on a Pillar thread, and the Bukkit API is main-thread
     * only.
     */
    private void reply(CommandSender sender, Component message) {
        getServer().getScheduler().runTask(this, () -> sender.sendMessage(message));
    }
}
