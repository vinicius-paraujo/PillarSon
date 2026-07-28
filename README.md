<p align="center">
  <img alt="PillarSon" src="assets/logo.svg" width="320">
</p>

<br>

This is a demonstration project. It shows what [Pillar](https://github.com/vinicius-paraujo/Pillar) can do, the kind of problem it fits, and gives you a small base to start your own application on top of the Pillar API.

It is deliberately tiny: one command, one message type, roughly a hundred lines of code you can read in a sitting.

## The problem

Pillar is about making servers talk to each other well. That sounds like a small thing, but passing information between servers is one of the most reliable sources of headaches in a network, and it shows up in almost every feature you build.

Take a concrete case. Your network has several Skyblock servers, and someone asks to load island `123`.

Which server loads it? If two players ask at the same moment and land on different servers, both will happily load the same island. Both accept edits. One copy wins when the world saves, and the other quietly disappears — duplicated items, reverted builds, and a support ticket nobody can reproduce.

The servers need to agree on a single owner before anyone touches the world. Pillar gives you that agreement.

## What this example does

`/loadisland <islandId>` asks Pillar for exclusive ownership of that island and announces the result to the rest of the network.

1. The server calls `leases().acquire(new ResourceKey("island:" + islandId), 5 minutes)`.
2. The returned `CompletableFuture<Optional<Lease>>` resolves one of two ways:
   - **empty** — another server already holds the island. The player is told, and nothing is announced.
   - **present** — this server is the owner. It broadcasts `ISLAND_LOADED` to the rest of the network.
3. Every other server, proxy included, receives the broadcast and logs who claimed the island. The origin comes from `MessageContext.senderId()`, so the payload carries only the island ID.

Loading the world itself is deliberately absent. Pillar settles *who* owns the island, and your game plugin decides what owning it means.

## Reading the source

| File | What it demonstrates |
|---|---|
| [`IslandProtocol.java`](src/main/java/br/com/markineo/pillarSon/IslandProtocol.java) | Declaring a `PillarMessage` once and sharing it between both sides. |
| [`PillarSon.java`](src/main/java/br/com/markineo/pillarSon/PillarSon.java) | Paper entry point: acquiring a lease, branching on contention, broadcasting, and hopping back to the main thread. |
| [`PillarSonVelocity.java`](src/main/java/br/com/markineo/pillarSon/PillarSonVelocity.java) | Velocity entry point: the same listener, no platform-specific handling. |

Three details in that code are easy to get wrong and worth copying:

- **`acquire` reports contention through an empty `Optional`.** Treating the result as a plain `Lease` compiles, and then reports success on every call, including the ones that lost the race. The `exceptionally` branch only fires on infrastructure failure.
- **Futures complete on a Pillar thread.** Touching the Bukkit API from a callback is unsafe, so this example hops through the Bukkit scheduler before sending chat. Velocity has no main thread and needs no hop.
- **`broadcast` excludes the sender.** A server never receives its own announcement, so anything the local server must also do has to happen alongside the call.

## Guarantees and limits

The lease is bounded by a TTL. If the owning server freezes or loses Redis, the lease expires on its own and another server can claim the island, while the original owner may still believe it holds it and keep writing. Mutual exclusion holds while servers are healthy, and breaks once one is cut off. Guarding work where two writers overlapping for a few seconds causes real damage needs more than a lease.

This example also never renews or releases, so the claim simply lapses after five minutes. Production code holding a resource for longer should renew on a schedule and release when done.

Message delivery is at-least-once, so a handler can see the same payload twice. The listener here only logs, which is naturally idempotent. Anything with side effects has to tolerate the repeat.

## Running it

**Prerequisites:** Java 25, Redis, a Velocity proxy, one or more Paper servers, and the Pillar plugin installed and connected on all of them. Start from the [Pillar installation guide](https://pillar.markineo.com.br/user/installation/) — PillarSon needs a working Pillar setup to do anything.

```bash
./gradlew build
```

The jar lands in `build/libs/`. It carries both entry points, so the same file goes into `plugins/` on the Paper servers and on the proxy. `pillar-api` is `compileOnly` and provided at runtime by the Pillar plugin, so nothing needs shading.

To see the coordination work, run `/loadisland 123` on one Paper server and watch the proxy console report the claim. Then run the same command on a second server: it reports the island as already held, and stays quiet on the wire.

## License

[Apache 2.0](LICENSE.md), the same as Pillar.
