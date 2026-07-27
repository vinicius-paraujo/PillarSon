# PillarSon

A minimal example plugin demonstrating how to consume the **Pillar** API to solve real-world infrastructure problems on Minecraft networks.

## The Scenario: Skyblock Island Loading

Imagine you have a network with 10 Skyblock nodes and a single Proxy. When a player wants to visit `island_123`, the network must guarantee that:
1. The island is loaded on **exactly one** server.
2. If two players try to load the same island at the exact same time, they don't load it twice on different servers.
3. Once the island is loaded, the rest of the network knows where it is so they can route players to it.

Pillar solves this using **Leases** (for mutual exclusion) and **Messaging** (for network-wide broadcasts).

## How it works

1. A player runs `/loadisland 123` on a Paper server.
2. The server attempts to acquire a distributed lease for `island:123` for 5 minutes.
3. If it succeeds, it has the exclusive right to load the island. It then uses Pillar to `broadcast` an `ISLAND_LOADED` message to the entire network.
4. The Velocity proxy (and other Paper servers) receive this message and log it, simulating updating their internal routers.
5. If another server tries to acquire the lease for `island:123`, it fails fast, preventing corruption.

## Usage

1. Compile the plugin using `./gradlew shadowJar`.
2. Place the jar in the `plugins/` folder of both your Paper servers and Velocity proxy (alongside the Pillar plugin).
3. Connect and run `/loadisland <island_id>` on any Paper server.
4. Watch the proxy console receive the network alert!
